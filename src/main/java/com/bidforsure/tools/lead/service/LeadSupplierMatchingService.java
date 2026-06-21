package com.bidforsure.tools.lead.service;

import com.bidforsure.tools.lead.models.LeadItem;
import com.bidforsure.tools.lead.models.LeadItemMapping;
import com.bidforsure.tools.lead.repositories.LeadItemMappingRepository;
import com.bidforsure.tools.lead.repositories.LeadItemRepository;
import com.bidforsure.tools.products.models.MasterEquipment;
import com.bidforsure.tools.products.models.Product;
import com.bidforsure.tools.products.repositories.MasterEquipmentRepository;
import com.bidforsure.tools.settings.models.Address;
import com.bidforsure.tools.supplier.models.SupplierEquipment;
import com.bidforsure.tools.supplier.repositories.SupplierEquipmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service responsible for matching lead items with supplier equipment.
 *
 * Matching Strategy:
 * 1. Primary: Match by Product (which lead item specifies)
 * 2. Secondary: Find all MasterEquipment items for that Product
 * 3. Scoring: Location + Capacity Range + Equipment Compatibility
 *
 * Location priority: pincode -> city -> state -> outside
 * Capacity: Matches equipment within lead's capacity range (if Product has min/max)
 *
 * Executes asynchronously to avoid blocking lead creation.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class LeadSupplierMatchingService {

    private final SupplierEquipmentRepository supplierEquipmentRepository;
    private final MasterEquipmentRepository masterEquipmentRepository;
    private final LeadItemMappingRepository leadItemMappingRepository;
    private final LeadItemRepository leadItemRepository;
    // Location scoring weights (total: 40 points for location)
    private static final int PINCODE_MATCH_SCORE = 40;
    private static final int CITY_MATCH_SCORE = 25;
    private static final int STATE_MATCH_SCORE = 15;
    private static final int OUTSIDE_MATCH_SCORE = 5;

    // Equipment scoring weights (total: 60 points for equipment)
    private static final int EQUIPMENT_TYPE_MATCH_SCORE = 30;
    private static final int QUANTITY_MATCH_BONUS = 5;
    private static final int CONDITION_GOOD_BONUS = 5;
    private static final int CAPACITY_RANGE_MATCH_BONUS = 20;
    private static final int CAPACITY_RANGE_PARTIAL_MATCH_BONUS = 10;

    /**
     * Asynchronously matches a lead item with supplier equipment and creates mappings.
     * Matches based on Product (which contains capacity ranges).
     * This method runs in a separate thread to avoid blocking the lead creation process.
     *
     * @param leadItemTemp The lead item to match with supplier equipment
     */
    @Async("leadMatchingExecutor")
    @Transactional
    public void matchLeadItemWithSuppliers(LeadItem leadItemTemp) {
        try {
            final LeadItem leadItem = leadItemRepository.findById(leadItemTemp.getLeadItemId()).orElse(leadItemTemp);
            log.info("Starting async matching for lead item: {} with product: {}",
                leadItem.getLeadItemId(),
                leadItem.getProduct() != null ? leadItem.getProduct().getId() : "null");

            // Fetch all available supplier equipment that matches the product
            List<SupplierEquipment> potentialMatches = findPotentialMatches(leadItem);

            if (potentialMatches.isEmpty()) {
                log.warn("No potential matches found for lead item: {} with product: {}",
                    leadItem.getLeadItemId(),
                    leadItem.getProduct() != null ? leadItem.getProduct().getId() : "null");
                return;
            }

            Set<Long> existingEquipmentIds = Optional.ofNullable(leadItemMappingRepository.findByLeadItem(leadItem))
                .orElse(Collections.emptySet())
                .stream()
                .map(mapping -> mapping.getSupplierEquipment().getEquipmentId())
                .collect(Collectors.toSet());
            // Score and create mappings
            List<LeadItemMapping> mappings = potentialMatches.stream()
                .filter(supplierEq -> !existingEquipmentIds.contains(supplierEq.getEquipmentId())) // Avoid duplicates
                .map(supplierEq -> createMapping(leadItem, supplierEq))
                .filter(supplierEquipment -> supplierEquipment.getMatchScore() >= 40)
                .sorted(Comparator.comparing(LeadItemMapping::getMatchScore).reversed())
                .collect(Collectors.toList());

            if (mappings.isEmpty()) {
                log.warn("No suitable matches found for lead item: {} after scoring", leadItem.getLeadItemId());
                return;
            }

            // Save all mappings
            leadItemMappingRepository.saveAll(mappings);
            log.info("Successfully created {} mappings for lead item: {} (product: {})", mappings.size(), leadItem.getLeadItemId(), leadItem.getProduct() != null ? leadItem.getProduct().getId() : "null");
        } catch (Exception e) {
            log.error("Error matching lead item {} with suppliers", leadItemTemp.getLeadItemId(), e);
        }
    }

    /**
     * Finds all supplier equipment that can potentially match this lead item.
     *
     * Strategy:
     * 1. Get the Product from lead item
     * 2. Find all MasterEquipment items belonging to this Product
     * 3. Find all available SupplierEquipment for those MasterEquipment items
     * 4. Filter by availability, verification, and quantity
     */
    private List<SupplierEquipment> findPotentialMatches(LeadItem leadItem) {
        Product product = leadItem.getProduct();

        // If no product is set, we can't match
        if (product == null) {
            log.warn("Lead item {} has no product set - cannot match", leadItem.getLeadItemId());
            return Collections.emptyList();
        }

        // Find all master equipment items for this product
        List<MasterEquipment> productEquipments = masterEquipmentRepository.findByProduct(product);

        if (productEquipments.isEmpty()) {
            log.warn("No master equipment found for product: {}", product.getId());
            return Collections.emptyList();
        }

        // Get all supplier equipment that belongs to any of these master equipment types
        return productEquipments.stream()
            .flatMap(masterEq -> {
                List<SupplierEquipment> supplierEqs = supplierEquipmentRepository.findAvailableEquipmentByTypeAndQuantity(
                    masterEq,
                    leadItem.getQuantity()
                );
                return supplierEqs.stream();
            })
            .distinct()
            .collect(Collectors.toList());
    }

    /**
     * Creates a LeadItemMapping with a calculated match score.
     * Score is based on:
     * 1. Location proximity (pincode > city > state > outside) - 40 points max
     * 2. Equipment compatibility (availability, quantity, condition) - 60 points max
     * 3. Capacity range match (if Product has min/max capacity) - 10 points bonus
     */
    private LeadItemMapping createMapping(LeadItem leadItem, SupplierEquipment supplierEquipment) {
        LeadItemMapping mapping = new LeadItemMapping();
        mapping.setLeadItem(leadItem);
        mapping.setSupplierEquipment(supplierEquipment);
        int totalScore = getMatchScore(leadItem, supplierEquipment);
        mapping.setMatchScore(totalScore);
        mapping.setIsMatched(totalScore >= 40); // Consider it a match if score is 40 or above
        return mapping;
    }

    private int getMatchScore(LeadItem leadItem, SupplierEquipment supplierEquipment) {
        // Calculate location score
        int locationScore = calculateLocationScore(leadItem.getLead().getJobsiteAddress(), supplierEquipment.getCurrentLocationAddress());
        // Calculate equipment score
        int equipmentScore = calculateEquipmentScore(leadItem, supplierEquipment);
        // Calculate capacity match bonus (if applicable)
        int capacityBonus = calculateCapacityMatchBonus(leadItem, supplierEquipment);
        // Total score out of 100
        return Math.min(100, locationScore + equipmentScore + capacityBonus);
    }

    /**
     * Calculates location-based score with priority:
     * Pincode match (40) > City match (25) > State match (15) > Outside (5)
     */
    private int calculateLocationScore(Address jobsiteAddress, Address supplierAddress) {
        if (jobsiteAddress == null || supplierAddress == null) {
            return OUTSIDE_MATCH_SCORE; // Default low score if addresses unavailable
        }

        // Check pincode match (most specific)
        if (jobsiteAddress.getPincode() != null
            && jobsiteAddress.getPincode().equals(supplierAddress.getPincode())) {
            return PINCODE_MATCH_SCORE;
        }

        // Check city match
        if (jobsiteAddress.getCity() != null
            && jobsiteAddress.getCity().equalsIgnoreCase(supplierAddress.getCity())) {
            return CITY_MATCH_SCORE;
        }

        // Check state match
        if (jobsiteAddress.getState() != null
            && jobsiteAddress.getState().equalsIgnoreCase(supplierAddress.getState())) {
            return STATE_MATCH_SCORE;
        }

        // Default: outside (different state)
        return OUTSIDE_MATCH_SCORE;
    }


    private int calculateEquipmentScore(LeadItem leadItem, SupplierEquipment supplierEquipment) {
        int score = 0;

        // Equipment type match (should be 30 if we reach here, as filtered earlier)
        if (supplierEquipment.getMasterEquipment() != null) {
            score += EQUIPMENT_TYPE_MATCH_SCORE;
        }

        // Quantity match bonus (if quantity matches exactly or exceeds requirement)
        if (supplierEquipment.getQuantity() >= leadItem.getQuantity()) {
            score += QUANTITY_MATCH_BONUS;
        }

        // Condition bonus
        if (supplierEquipment.getConditionStatus() != null) {
            score += CONDITION_GOOD_BONUS;
        }

        return score;
    }

    /**
     * Calculates capacity range matching bonus.
     *
     * Matches capacity based on:
     * 1. Capacity unit must match (TON, METER, etc.) - mandatory
     * 2. Min/max capacity checks only if both are present in product
     * 3. If only one bound is set, checks against that bound
     * 4. If no bounds are set, gives bonus for unit match only
     *
     * @return Bonus points (0-10) if capacity matches, 0 otherwise
     */
    private int calculateCapacityMatchBonus(LeadItem leadItem, SupplierEquipment supplierEquipment) {
        Product product = leadItem.getProduct();
        MasterEquipment masterEq = supplierEquipment.getMasterEquipment();

        if (product == null || masterEq == null) {
            return 0;
        }

        if (masterEq.getCapacity() == null || masterEq.getUnit() == null) {
            return 0;
        }

        if (product.getCapacityUnit() == null || !product.getCapacityUnit().equals(masterEq.getUnit())) {
            return 0;
        }

        // Units match! Now check capacity range
        Double minCapacity = product.getMinCapacity();
        Double maxCapacity = product.getMaxCapacity();
        Double equipmentCapacity = masterEq.getCapacity();

        // Case 1: No bounds set - give bonus for unit match alone
        if (minCapacity == null && maxCapacity == null) {
            return CAPACITY_RANGE_PARTIAL_MATCH_BONUS; // Half bonus for unit match with no capacity constraints
        }

        // Case 2: Both bounds are set
        if (minCapacity != null && maxCapacity != null) {
            // If capacity is within acceptable range, give full bonus
            if (equipmentCapacity >= minCapacity && equipmentCapacity <= maxCapacity) {
                return CAPACITY_RANGE_MATCH_BONUS;
            }

            // Partial match: equipment capacity is close to range (within 20% margin)
            double margin = (maxCapacity - minCapacity) * 0.2;
            if (equipmentCapacity >= (minCapacity - margin) && equipmentCapacity <= (maxCapacity + margin)) {
                return CAPACITY_RANGE_PARTIAL_MATCH_BONUS; // Half bonus for partial match
            }
            return 0; // Outside range
        }

        // Case 3: Only minCapacity is set
        if (minCapacity != null) {
            if (equipmentCapacity >= minCapacity) {
                return CAPACITY_RANGE_MATCH_BONUS;
            }
            // Allow 10% below minimum for partial match
            if (equipmentCapacity >= (minCapacity * 0.9)) {
                return CAPACITY_RANGE_PARTIAL_MATCH_BONUS;
            }
            return 0;
        }

        // Case 4: Only maxCapacity is set
        if (maxCapacity != null) {
            if (equipmentCapacity <= maxCapacity) {
                return CAPACITY_RANGE_MATCH_BONUS;
            }
            // Allow 10% above maximum for partial match
            if (equipmentCapacity <= (maxCapacity * 1.1)) {
                return CAPACITY_RANGE_PARTIAL_MATCH_BONUS;
            }
            return 0;
        }
        return 0;
    }
}
