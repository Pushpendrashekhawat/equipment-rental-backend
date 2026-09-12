package com.bidforsure.tools.lead.service;

import com.bidforsure.tools.lead.config.MatchingProperties;
import com.bidforsure.tools.lead.enums.GeoRing;
import com.bidforsure.tools.lead.enums.ItemStatus;
import com.bidforsure.tools.lead.enums.LeadStatus;
import com.bidforsure.tools.lead.enums.MatchingStopReason;
import com.bidforsure.tools.lead.models.Lead;
import com.bidforsure.tools.lead.models.LeadItem;
import com.bidforsure.tools.lead.models.LeadItemMapping;
import com.bidforsure.tools.lead.repositories.LeadItemMappingRepository;
import com.bidforsure.tools.lead.repositories.LeadItemRepository;
import com.bidforsure.tools.lead.service.matching.LeadItemMatchLock;
import com.bidforsure.tools.lead.service.matching.MatchingGeoHelper;
import com.bidforsure.tools.products.models.MasterEquipment;
import com.bidforsure.tools.products.models.Product;
import com.bidforsure.tools.products.repositories.MasterEquipmentRepository;
import com.bidforsure.tools.settings.models.Address;
import com.bidforsure.tools.supplier.enums.VerificationStatus;
import com.bidforsure.tools.supplier.models.SupplierEquipment;
import com.bidforsure.tools.supplier.repositories.SupplierEquipmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Matches lead items with eligible supplier equipment using nearest-first geo rings
 * and configurable batch size.
 *
 * <p>Follow-ups tracked in {@code docs/MATCHING_FOLLOWUPS.md}.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class LeadSupplierMatchingService {

    private final SupplierEquipmentRepository supplierEquipmentRepository;
    private final MasterEquipmentRepository masterEquipmentRepository;
    private final LeadItemMappingRepository leadItemMappingRepository;
    private final LeadItemRepository leadItemRepository;
    private final MatchingProperties matchingProperties;
    private final MatchingGeoHelper matchingGeoHelper;
    private final LeadItemMatchLock leadItemMatchLock;

    @Async("leadMatchingExecutor")
    @Transactional
    public void matchLeadItemWithSuppliers(LeadItem leadItemTemp) {
        if (leadItemTemp == null) {
            return;
        }
        matchLeadItemWithSuppliers(leadItemTemp.getLeadItemId());
    }

    @Async("leadMatchingExecutor")
    @Transactional
    public void matchLeadItemWithSuppliers(Long leadItemId) {
        runMatch(leadItemId, false, false);
    }

    @Async("leadMatchingExecutor")
    @Transactional
    public void expandMatchForLeadItem(Long leadItemId) {
        runMatch(leadItemId, true, false);
    }

    /**
     * Rematch after admin update of match-critical fields.
     * Keeps existing mappings (selectBatch skips them) and bypasses the quote-based matchingStopped gate.
     */
    @Async("leadMatchingExecutor")
    @Transactional
    public void rematchLeadItemKeepingMappings(Long leadItemId) {
        runMatch(leadItemId, false, true);
    }

    @Transactional
    public MatchResult matchLeadItemSynchronously(Long leadItemId, boolean forceExpand) {
        return runMatch(leadItemId, forceExpand, false);
    }

    private MatchResult runMatch(Long leadItemId, boolean forceExpand, boolean bypassQuoteStop) {
        if (!leadItemMatchLock.tryLock(leadItemId)) {
            log.info("Skipping match for lead item {}: another match/expand is already in flight", leadItemId);
            return MatchResult.empty("Match already in progress for this lead item");
        }
        try {
            LeadItem leadItem = leadItemRepository.findByIdWithLeadEagerLoaded(leadItemId).orElse(null);
            if (leadItem == null) {
                log.warn("Lead item {} not found for matching", leadItemId);
                return MatchResult.empty("Lead item not found");
            }

            Lead lead = leadItem.getLead();
            if (!isLeadMatchEligible(lead)) {
                log.info("Skipping match for lead item {}: lead status={}",
                    leadItemId, lead != null ? lead.getLeadStatus() : null);
                return MatchResult.empty("Lead not QUALIFIED");
            }
            if (Boolean.TRUE.equals(leadItem.getIsDeleted()) || isTerminalItemStatus(leadItem.getItemStatus())) {
                return MatchResult.empty("Lead item not eligible");
            }

            refreshMatchingStopForRun(leadItem, forceExpand, bypassQuoteStop);
            if (leadItem.getMatchingStopReason() == MatchingStopReason.QUOTE_ACCEPTED
                || (Boolean.TRUE.equals(leadItem.getMatchingStopped()) && !forceExpand && !bypassQuoteStop)) {
                log.info("Matching stopped for lead item {} (reason={})", leadItemId, leadItem.getMatchingStopReason());
                return MatchResult.empty("Matching already stopped");
            }

            if (forceExpand) {
                advanceExpansionState(leadItem);
            }

            GeoRing maxRing = Optional.ofNullable(leadItem.getCurrentGeoRing()).orElse(GeoRing.PINCODE);
            int upcomingRound = Optional.ofNullable(leadItem.getMatchRound()).orElse(0) + 1;
            boolean requireMinQuantity = upcomingRound < matchingProperties.getRelaxQuantityFromRound();
            boolean brandRelaxed = Boolean.TRUE.equals(leadItem.getBrandPreferenceRelaxed())
                || upcomingRound >= matchingProperties.getRelaxBrandFromRound();
            if (brandRelaxed && hasBrandPreference(leadItem)) {
                leadItem.setBrandPreferenceRelaxed(true);
            }

            List<RankedCandidate> ranked = findAndRankCandidates(leadItem, brandRelaxed, requireMinQuantity);
            Set<Long> existingEquipmentIds = Optional.ofNullable(leadItemMappingRepository.findByLeadItem(leadItem))
                .orElse(Set.of())
                .stream()
                .map(m -> m.getSupplierEquipment().getEquipmentId())
                .collect(Collectors.toSet());

            List<RankedCandidate> selected = selectBatch(ranked, existingEquipmentIds, maxRing);
            while (selected.size() < matchingProperties.getMaxMatchedSupplierCount()
                && maxRing != GeoRing.NATIONAL) {
                maxRing = maxRing.next();
                selected = selectBatch(ranked, existingEquipmentIds, maxRing);
            }

            int nextRound = Optional.ofNullable(leadItem.getMatchRound()).orElse(0) + 1;
            LocalDateTime now = LocalDateTime.now();

            if (selected.isEmpty()) {
                // Persist round/geo progress without starting the 2h SLA clock.
                leadItem.setCurrentGeoRing(maxRing);
                leadItem.setMatchRound(nextRound);
                String message = "No suppliers found";
                if (maxRing == GeoRing.NATIONAL) {
                    parkForOps(leadItem, MatchingStopReason.NO_SUPPLIERS_FOUND);
                    message = "No suppliers found — auto-matching parked by system";
                } else if (!forceExpand && !bypassQuoteStop
                    && nextRound >= matchingProperties.getMaxAutoExpandRounds()) {
                    parkForOps(leadItem, MatchingStopReason.MAX_AUTO_ROUNDS);
                    message = "Auto-matching round cap reached — parked by system";
                } else {
                    leadItemRepository.save(leadItem);
                }
                log.info("No suppliers matched for lead item {} (round={}, maxRing={}, brandRelaxed={}, requireMinQty={}, parked={}) — lastMatchedAt unchanged",
                    leadItemId, nextRound, maxRing, brandRelaxed, requireMinQuantity, leadItem.getMatchingStopped());
                return toResult(0, nextRound, maxRing, brandRelaxed, message, leadItem);
            }

            List<LeadItemMapping> mappings = new ArrayList<>();
            for (RankedCandidate candidate : selected) {
                LeadItemMapping mapping = new LeadItemMapping();
                mapping.setLeadItem(leadItem);
                mapping.setSupplierEquipment(candidate.equipment());
                mapping.setMatchScore(candidate.rankScore());
                mapping.setIsMatched(true);
                mapping.setMatchedDate(now);
                // Visibility timestamp only — outbound notification is a separate follow-up.
                mapping.setNotifiedAt(now);
                mapping.setMatchRound(nextRound);
                mapping.setGeoRing(candidate.geoRing());
                mappings.add(mapping);
            }

            leadItemMappingRepository.saveAll(mappings);
            if (leadItem.getItemStatus() == null || leadItem.getItemStatus() == ItemStatus.REQUESTED) {
                leadItem.setItemStatus(ItemStatus.MATCHED);
            }

            leadItem.setMatchRound(nextRound);
            leadItem.setCurrentGeoRing(maxRing);
            leadItem.setLastMatchedAt(now);
            if (!forceExpand && !bypassQuoteStop
                && nextRound >= matchingProperties.getMaxAutoExpandRounds()) {
                parkForOps(leadItem, MatchingStopReason.MAX_AUTO_ROUNDS);
            } else {
                leadItemRepository.save(leadItem);
            }

            log.info("Matched {} suppliers for lead item {} (round={}, maxRing={}, brandRelaxed={}, requireMinQty={})",
                mappings.size(), leadItemId, nextRound, maxRing, brandRelaxed, requireMinQuantity);

            String message = Boolean.TRUE.equals(leadItem.getMatchingStopped())
                && leadItem.getMatchingStopReason() == MatchingStopReason.MAX_AUTO_ROUNDS
                ? "Matched suppliers; auto-matching round cap reached — parked by system"
                : null;
            return toResult(mappings.size(), nextRound, maxRing, brandRelaxed, message, leadItem);
        } catch (RuntimeException e) {
            log.error("Error matching lead item {}", leadItemId, e);
            throw e;
        } catch (Exception e) {
            log.error("Error matching lead item {}", leadItemId, e);
            throw new IllegalStateException("Error matching lead item " + leadItemId + ": " + e.getMessage(), e);
        } finally {
            leadItemMatchLock.unlock(leadItemId);
        }
    }

    private List<RankedCandidate> selectBatch(List<RankedCandidate> ranked,
                                              Set<Long> existingEquipmentIds,
                                              GeoRing maxRing) {
        return ranked.stream()
            .filter(c -> !existingEquipmentIds.contains(c.equipment().getEquipmentId()))
            .filter(c -> c.geoRing().ordinal() <= maxRing.ordinal())
            .limit(matchingProperties.getMaxMatchedSupplierCount())
            .collect(Collectors.toList());
    }

    private List<RankedCandidate> findAndRankCandidates(LeadItem leadItem, boolean brandRelaxed,
                                                        boolean requireMinQuantity) {
        Product product = leadItem.getProduct();
        if (product == null) {
            log.warn("Lead item {} has no product — cannot match", leadItem.getLeadItemId());
            return List.of();
        }

        List<MasterEquipment> productEquipments = masterEquipmentRepository.findByProduct(product);

        if (productEquipments.isEmpty()) {
            log.warn("No master equipment for product {}, attempting fallback search by subcategory and capacity", product.getId());
            productEquipments = findFallbackMasterEquipment(product, leadItem);
            if (productEquipments.isEmpty()) {
                log.warn("Fallback search also failed for product {}", product.getId());
                return List.of();
            }
            log.info("Fallback search found {} master equipment for product {} by subcategory and capacity",
                productEquipments.size(), product.getId());
        }

        Address jobsite = leadItem.getLead() != null ? leadItem.getLead().getJobsiteAddress() : null;
        Integer minQty = Optional.ofNullable(leadItem.getQuantity()).orElse(1);

        List<RankedCandidate> candidates = new ArrayList<>();
        for (MasterEquipment masterEq : productEquipments) {
            if (!matchingGeoHelper.matchesCapacityRange(
                product, masterEq,
                leadItem.getExactCapacity(), leadItem.getExactCapacityUnit())) {
                continue;
            }
            if (!brandRelaxed && hasBrandPreference(leadItem)
                && !matchesExactModelPreference(leadItem, masterEq)) {
                continue;
            }

            List<SupplierEquipment> equipmentList =
                matchingProperties.isRequireLiveAvailability()
                    ? supplierEquipmentRepository.findEligibleEquipmentByTypeAndQuantity(
                    masterEq, minQty, requireMinQuantity,
                    matchingProperties.isVerifiedSuppliersOnly(), VerificationStatus.VERIFIED,
                    matchingProperties.isVerifiedEquipmentOnly())
                    : supplierEquipmentRepository.findEligibleEquipmentByTypeAndQuantitySoftAvailability(
                    masterEq, minQty, requireMinQuantity,
                    matchingProperties.isVerifiedSuppliersOnly(), VerificationStatus.VERIFIED,
                    matchingProperties.isVerifiedEquipmentOnly());

            for (SupplierEquipment se : equipmentList) {
                Address supplierLoc = matchingGeoHelper.resolveSupplierLocation(
                    se.getCurrentLocationAddress(),
                    se.getSupplier() != null ? se.getSupplier().getRegisteredAddress() : null);
                GeoRing ring = matchingGeoHelper.classifyRing(jobsite, supplierLoc);
                boolean brandMatch = matchesExactModelPreference(leadItem, masterEq);
                boolean yearMatch = matchingGeoHelper.matchesYearPreference(
                    leadItem.getPreferredYear(), se.getManufacturingYear());
                int capacityScore = matchingGeoHelper.capacityClosenessScore(
                    product, masterEq, leadItem.getExactCapacity());
                int availabilityBoost = Boolean.TRUE.equals(se.getIsAvailable()) ? 5 : 0;
                int supplierQty = Optional.ofNullable(se.getQuantity()).orElse(0);
                int quantityBoost = supplierQty >= minQty ? 40 : Math.min(supplierQty, 10);
                int exactModelBoost = brandMatch ? 50 : 0;
                int yearBoost = matchingGeoHelper.yearPreferenceBoost(
                    leadItem.getPreferredYear(), se.getManufacturingYear());
                int rankScore = (GeoRing.NATIONAL.ordinal() - ring.ordinal()) * 100
                    + exactModelBoost
                    + yearBoost
                    + capacityScore
                    + availabilityBoost
                    + quantityBoost;

                candidates.add(new RankedCandidate(se, ring, rankScore, brandMatch, yearMatch));
            }
        }

        return candidates.stream()
            .collect(Collectors.toMap(
                c -> c.equipment().getEquipmentId(),
                c -> c,
                (a, b) -> a.rankScore() > b.rankScore() ? a : b))
            .values()
            .stream()
            .sorted(Comparator
                .comparingInt((RankedCandidate c) -> c.geoRing().ordinal())
                .thenComparing((RankedCandidate c) -> c.exactModelMatch() ? 0 : 1)
                .thenComparing((RankedCandidate c) -> c.yearMatch() ? 0 : 1)
                .thenComparing((RankedCandidate c) -> {
                    int qty = Optional.ofNullable(c.equipment().getQuantity()).orElse(0);
                    return qty >= minQty ? 0 : 1;
                })
                .thenComparing(Comparator.comparingInt(RankedCandidate::rankScore).reversed()))
            .collect(Collectors.toList());
    }

    private void advanceExpansionState(LeadItem leadItem) {
        GeoRing current = Optional.ofNullable(leadItem.getCurrentGeoRing()).orElse(GeoRing.PINCODE);
        if (current != GeoRing.NATIONAL) {
            leadItem.setCurrentGeoRing(current.next());
        }
    }

    /**
     * Parks auto-matching after ops accepts a quote. Does not inspect submitted-quote volume.
     */
    public void parkMatchingOnQuoteAccepted(LeadItem leadItem) {
        leadItem.setMatchingStopped(true);
        leadItem.setMatchingStopReason(MatchingStopReason.QUOTE_ACCEPTED);
        leadItemRepository.save(leadItem);
    }

    /**
     * Legacy rows parked on quote submit ({@link MatchingStopReason#QUOTES_RECEIVED})
     * resume auto-match. Never clears {@link MatchingStopReason#QUOTE_ACCEPTED}.
     */
    public void clearLegacyQuotesReceivedPark(LeadItem leadItem) {
        if (leadItem.getMatchingStopReason() == MatchingStopReason.QUOTES_RECEIVED) {
            clearMatchingStop(leadItem);
            leadItemRepository.save(leadItem);
        }
    }

    private void refreshMatchingStopForRun(LeadItem leadItem, boolean forceExpand, boolean bypassQuoteStop) {
        clearLegacyQuotesReceivedPark(leadItem);
        if (forceExpand || bypassQuoteStop) {
            if (leadItem.getMatchingStopReason() != MatchingStopReason.QUOTE_ACCEPTED
                && leadItem.getItemStatus() != ItemStatus.ACCEPTED) {
                clearMatchingStop(leadItem);
            }
        }
    }

    public boolean shouldAutoExpand(LeadItem leadItem) {
        if (Boolean.TRUE.equals(leadItem.getIsDeleted()) || isTerminalItemStatus(leadItem.getItemStatus())) {
            return false;
        }
        Lead lead = leadItem.getLead();
        if (!isLeadMatchEligible(lead)) {
            return false;
        }
        clearLegacyQuotesReceivedPark(leadItem);
        if (Boolean.TRUE.equals(leadItem.getMatchingStopped())) {
            return false;
        }
        int round = Optional.ofNullable(leadItem.getMatchRound()).orElse(0);
        // Already fully expanded with no successful batch — park leftover infinite-retry items.
        if (leadItem.getLastMatchedAt() == null
            && leadItem.getCurrentGeoRing() == GeoRing.NATIONAL
            && round > 0) {
            parkForOps(leadItem, MatchingStopReason.NO_SUPPLIERS_FOUND);
            return false;
        }
        if (round >= matchingProperties.getMaxAutoExpandRounds()) {
            parkForOps(leadItem, MatchingStopReason.MAX_AUTO_ROUNDS);
            return false;
        }
        LocalDateTime lastMatched = leadItem.getLastMatchedAt();
        if (lastMatched == null) {
            return true;
        }
        return lastMatched.plusHours(matchingProperties.getResponseTimeoutHours()).isBefore(LocalDateTime.now());
    }

    private boolean isLeadMatchEligible(Lead lead) {
        if (lead == null || lead.getLeadStatus() == null) {
            return false;
        }
        LeadStatus status = lead.getLeadStatus();
        return status == LeadStatus.QUALIFIED || status == LeadStatus.UNDER_NEGOTIATION;
    }

    private boolean isTerminalItemStatus(ItemStatus status) {
        return status == ItemStatus.CANCELLED
            || status == ItemStatus.FULFILLED
            || status == ItemStatus.ACCEPTED;
    }

    private boolean hasBrandPreference(LeadItem leadItem) {
        if (StringUtils.hasText(leadItem.getPreferredBrand()) || StringUtils.hasText(leadItem.getPreferredModel())) {
            return true;
        }
        return leadItem.getMasterEquipment() != null;
    }

    /**
     * Round-1 exact preference:
     * - Linked master equipment → ID equality
     * - Else preferredBrand / preferredModel vs candidate master
     * Year is ranking-only and never gates eligibility here.
     */
    private boolean matchesExactModelPreference(LeadItem leadItem, MasterEquipment masterEq) {
        if (masterEq == null) {
            return false;
        }
        if (leadItem.getMasterEquipment() != null
            && leadItem.getMasterEquipment().getId() != null) {
            return leadItem.getMasterEquipment().getId().equals(masterEq.getId());
        }
        return matchingGeoHelper.matchesBrandPreference(
            leadItem.getPreferredBrand(), leadItem.getPreferredModel(), masterEq);
    }

    /**
     * Fallback: if product has no directly linked master equipment, search by:
     * 1. Product's subcategories
     * 2. Matching capacity unit
     * 3. Capacity within product's min/max range
     */
    private List<MasterEquipment> findFallbackMasterEquipment(Product product, LeadItem leadItem) {
        if (product == null || product.getSubcategories() == null || product.getSubcategories().isEmpty()) {
            return List.of();
        }
        if (product.getCapacityUnit() == null || product.getMinCapacity() == null || product.getMaxCapacity() == null) {
            return List.of();
        }
        //fallback cannot be on (product.getMinCapacity() + product.getMaxCapacity()) / 2, think of better fallback
        Double targetCapacity = leadItem.getExactCapacity() != null ? leadItem.getExactCapacity() :
            (product.getMinCapacity() + product.getMaxCapacity()) / 2;

        return masterEquipmentRepository.findBySimilarCapacityAndSubcategory(
            product.getSubcategories(),
            product.getCapacityUnit(),
            product.getMinCapacity(),
            product.getMaxCapacity(),
            targetCapacity
        );
    }

    private void clearMatchingStop(LeadItem leadItem) {
        leadItem.setMatchingStopped(false);
        leadItem.setMatchingStopReason(null);
    }

    private void parkForOps(LeadItem leadItem, MatchingStopReason reason) {
        leadItem.setMatchingStopped(true);
        leadItem.setMatchingStopReason(reason);
        leadItemRepository.save(leadItem);
        log.info("Parked lead item {} for ops (reason={}, round={}, geoRing={})",
            leadItem.getLeadItemId(),
            reason,
            leadItem.getMatchRound(),
            leadItem.getCurrentGeoRing());
    }

    private MatchResult toResult(int mappedCount, int matchRound, GeoRing geoRing,
                                 boolean brandRelaxed, String message, LeadItem leadItem) {
        return new MatchResult(
            mappedCount,
            matchRound,
            geoRing,
            brandRelaxed,
            message,
            Boolean.TRUE.equals(leadItem.getMatchingStopped()),
            leadItem.getMatchingStopReason());
    }

    private record RankedCandidate(SupplierEquipment equipment, GeoRing geoRing, int rankScore,
                                   boolean exactModelMatch, boolean yearMatch) {}

    public record MatchResult(int mappedCount, int matchRound, GeoRing geoRing,
                              boolean brandRelaxed, String message,
                              boolean matchingStopped, MatchingStopReason matchingStopReason) {
        static MatchResult empty(String message) {
            return new MatchResult(0, 0, null, false, message, false, null);
        }
    }
}
