package com.bidforsure.tools.lead.service;

import com.bidforsure.tools.cartCheckout.repositories.CartRepo;
import com.bidforsure.tools.cartCheckout.services.CartService;
import com.bidforsure.tools.enums.AddressType;
import com.bidforsure.tools.lead.dtos.*;
import com.bidforsure.tools.lead.enums.GeoRing;
import com.bidforsure.tools.lead.enums.ItemStatus;
import com.bidforsure.tools.lead.enums.LeadStatus;
import com.bidforsure.tools.lead.enums.MatchingStopReason;
import com.bidforsure.tools.lead.constant.LeadConstants;
import com.bidforsure.tools.lead.mapper.LeadDataMapper;
import com.bidforsure.tools.lead.models.Lead;
import com.bidforsure.tools.lead.models.LeadItem;
import com.bidforsure.tools.lead.models.LeadItemMapping;
import com.bidforsure.tools.lead.models.LeadPayment;
import com.bidforsure.tools.lead.repositories.LeadItemMappingRepository;
import com.bidforsure.tools.lead.repositories.LeadItemRepository;
import com.bidforsure.tools.lead.repositories.LeadPaymentRepository;
import com.bidforsure.tools.lead.repositories.LeadRepository;
import com.bidforsure.tools.lead.repositories.LeadItemSearchSpecification;
import com.bidforsure.tools.lead.repositories.SupplierQuoteItemRepository;
import com.bidforsure.tools.lead.service.matching.MatchingGeoHelper;
import com.bidforsure.tools.payments.RazorpayService;
import com.bidforsure.tools.products.models.MasterEquipment;
import com.bidforsure.tools.products.models.Product;
import com.bidforsure.tools.products.repositories.MasterEquipmentRepository;
import com.bidforsure.tools.products.repositories.ProductRepo;
import com.bidforsure.tools.settings.dtos.AddressRequest;
import com.bidforsure.tools.settings.models.Address;
import com.bidforsure.tools.settings.repositories.AddressRepository;
import com.bidforsure.tools.supplier.enums.RentalUnit;
import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.supplier.models.SupplierEquipment;
import com.bidforsure.tools.supplier.repositories.SupplierEquipmentRepository;
import com.bidforsure.tools.supplier.repositories.SupplierRepository;
import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.users.models.UserRole;
import com.bidforsure.tools.users.repositories.UserRepo;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LeadServiceImpl implements LeadService {

    private final LeadItemRepository leadItemRepository;
    private final LeadRepository leadRepository;
    private final ProductRepo productRepo;
    private final MasterEquipmentRepository masterEquipmentRepository;
    private final LeadItemMappingRepository leadItemMappingRepository;
    private final SupplierRepository supplierRepository;
    private final SupplierEquipmentRepository supplierEquipmentRepository;
    private final LeadPaymentRepository leadPaymentRepository;
    private final SupplierQuoteItemRepository supplierQuoteItemRepository;
    private final RazorpayService razorpayService;
    private final UserRepo userRepo;
    private final AddressRepository addressRepository;
    private final LeadSupplierMatchingService leadSupplierMatchingService;
    private final MatchingGeoHelper matchingGeoHelper;
    private final CartRepo cartRepo;
    private final CartService cartService;

    @Override
    @Transactional(readOnly = true)
    @Cacheable(
        value = "leads",
        key = "new com.bidforsure.tools.lead.cache.LeadCacheKey(" +
            "#filter, " +
            "#pageable.pageNumber, " +
            "#pageable.pageSize, " +
            "#pageable.sort.toString()" +
            ")"
    )
    public Page<LeadListingResponseDTO> getAllLeads(LeadSearchFilterDTO filter, Pageable pageable) {
        return leadItemRepository.findAll(LeadItemSearchSpecification.buildSearchSpec(filter), pageable)
            .map(leadItem -> LeadDataMapper.mapLeadItemToResponseDTO(null, leadItem, null));
    }

    @Transactional(readOnly = true)
    @Override
    public LeadItemDetailsResponseDTO getLeadItemDetails(User user, Long leadItemId, boolean isMyLeadItem) {
        LeadItem leadItem = leadItemRepository.findByLeadItemIdAndIsDeletedFalse(leadItemId)
            .orElseThrow(() -> new NoSuchElementException("Lead Item Not Found with id: " + leadItemId));
        Supplier supplier = supplierRepository.findByUser(user)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));
        LeadItemMapping leadItemMapping = null;
        if (isMyLeadItem) {
            leadItemMapping = leadItemMappingRepository.findByLeadItemAndSupplierEquipment_Supplier(leadItem, supplier).stream().findFirst().orElse(null);
        }
        return isMyLeadItem
            ? LeadDataMapper.mapLeadItemDetailsToMyLeadDetailsResponseDTO(supplier, leadItem, leadItemMapping)
            : LeadDataMapper.mapLeadItemDetailsToResponseDTO(leadItem);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LeadListingResponseDTO> getSupplierLeads(User user, LeadSearchFilterDTO filter, Pageable pageable) {
        Supplier supplier = supplierRepository.findByUser(user)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));

        // If no filters, use the mapped leads for suppliers
        if (isFilterEmpty(filter)) {
            return leadItemMappingRepository.findBySupplierEquipment_SupplierOrderByLeadItem_CreatedDateDesc(supplier, pageable)
                .map(leadItemMapping -> LeadDataMapper.mapLeadItemToResponseDTO(supplier, leadItemMapping.getLeadItem(), leadItemMapping));
        }

        // Apply filters to mapped leads only
        return leadItemRepository.findAll(LeadItemSearchSpecification.buildSupplierSearchSpec(filter, supplier), pageable)
            .map(leadItem -> {
                LeadItemMapping leadItemMapping = leadItemMappingRepository.findByLeadItemAndSupplierEquipment_Supplier(leadItem, supplier).stream().findFirst().orElse(null);
                return LeadDataMapper.mapLeadItemToResponseDTO(supplier, leadItem, leadItemMapping);
            });
    }

    /**
     * Check if filter is empty (no filters applied)
     */
    private boolean isFilterEmpty(LeadSearchFilterDTO filter) {
        return filter == null || (
            filter.getLeadId() == null &&
            filter.getCategoryId() == null &&
            filter.getCategoryName() ==  null &&
            filter.getSubcategoryName() == null  &&
            filter.getSubcategoryId() == null &&
            filter.getProductName() == null &&
            filter.getLocation() == null &&
            filter.getLeadNumber() == null &&
            filter.getLeadTitle() == null &&
            filter.getCity() == null &&
            filter.getState() == null &&
            filter.getBrand() == null &&
            filter.getModel() == null
        );
    }

    @Transactional
    @Override
    public CreateLeadResponse createLead(User user, CreateLeadRequest request) {
        LeadDataMapper.mapToUser(user, request);
        userRepo.save(user);
        Address jobsiteAddress = LeadDataMapper.mapAddressRequestToAddress(request.getJobsiteAddress(), AddressType.JOBSITE);
        Address billingAddress;
        if (request.isSameBillAddress()) {
            billingAddress = LeadDataMapper.mapAddressRequestToAddress(request.getJobsiteAddress(), AddressType.BILLING);
        } else {
            billingAddress = LeadDataMapper.mapAddressRequestToAddress(request.getBillingAddress(), AddressType.BILLING);
        }
        addressRepository.saveAll(List.of(jobsiteAddress, billingAddress));
        Lead lead = LeadDataMapper.mapCreateLeadRequestToLead(
            user, request, jobsiteAddress, billingAddress, nextLeadNumber());
        List<LeadItem> leadItems = request.getItems().stream()
            .map(itemRequest -> createLeadItem(lead, itemRequest, request))
            .toList();
        lead.setItems(leadItems);
        Lead savedLead = saveLeadWithLeadNumberRetry(lead);
        LeadPayment leadPayment = leadPaymentRepository.save(LeadDataMapper.mapToLeadPaymentInitialValues(savedLead, request));
        cartRepo.findByUser(user).ifPresent(cartService::clearCart);
        razorpayService.createPaymentLink(savedLead, leadPayment);

        // Matching is gated on QUALIFIED — ops must qualify the lead first.
        return CreateLeadResponse.builder().leadId(savedLead.getLeadId())
            .leadNumber(savedLead.getLeadNumber())
            .bankReferenceId(leadPayment.getTransactionId())
            .bankPaymentLink(leadPayment.getBankPaymentLink())
            .status(savedLead.getLeadStatus().name())
            .message("Lead created successfully. Matching starts after ops qualifies the lead.")
            .build();
    }

    @Transactional
    @Override
    public CreateLeadResponse createLeadByAdmin(User adminUser, CreateLeadRequest request) {
        User renterUser = createUserIfNotExists(request);
        Address jobsiteAddress = LeadDataMapper.mapAddressRequestToAddress(request.getJobsiteAddress(), AddressType.JOBSITE);
        Address billingAddress;
        if (request.isSameBillAddress()) {
            billingAddress = LeadDataMapper.mapAddressRequestToAddress(request.getJobsiteAddress(), AddressType.BILLING);
        } else {
            billingAddress = LeadDataMapper.mapAddressRequestToAddress(request.getBillingAddress(), AddressType.BILLING);
        }
        addressRepository.saveAll(List.of(jobsiteAddress, billingAddress));
        Lead lead = LeadDataMapper.mapCreateLeadRequestToLead(
            renterUser, request, jobsiteAddress, billingAddress, nextLeadNumber());
        lead.setAdminCreated(true);
        lead.setLeadStatus(LeadStatus.QUALIFIED);
        lead.setVerified(true);
        List<LeadItem> leadItems = request.getItems().stream()
            .map(itemRequest -> createLeadItem(lead, itemRequest, request))
            .toList();
        lead.setItems(leadItems);
        double totalRentalAmount = leadItems.stream().mapToDouble(leadItem -> {
            if (leadItem.getRentalUnitRate() == null) {
                return 0.0;
            }
            double rentalAmount = leadItem.getRentalUnitRate() * leadItem.getQuantity();
            if (RentalUnit.MONTH.toString().equalsIgnoreCase(request.getRentalUnit())) {
                rentalAmount = rentalAmount / 30;
            } else if (RentalUnit.WEEK.toString().equalsIgnoreCase(request.getRentalUnit())) {
                rentalAmount = rentalAmount / 7;
            } else if (RentalUnit.HOUR.toString().equalsIgnoreCase(request.getRentalUnit())) {
                rentalAmount = rentalAmount * 8;
            }
            return rentalAmount * Optional.ofNullable(leadItem.getRentalDays()).orElse(0);
        }).sum();
        if (totalRentalAmount > 0) {
            if (request.isGstIncluded()) {
                // Total amount already includes GST
                double subTotal = totalRentalAmount / (1 + 0.18);
                double gstAmount = totalRentalAmount - subTotal;
                lead.setEstimatedSubTotal(subTotal);
                lead.setEstimatedRentalAmount(subTotal);
                lead.setEstimatedTotalGst(gstAmount);
                lead.setEstimatedTotalAmount(totalRentalAmount);
            } else {
                // GST is not included, so add it
                double gstAmount = totalRentalAmount * 0.18;
                double totalAmount = totalRentalAmount + gstAmount;
                lead.setEstimatedSubTotal(totalRentalAmount);
                lead.setEstimatedRentalAmount(totalRentalAmount);
                lead.setEstimatedTotalGst(gstAmount);
                lead.setEstimatedTotalAmount(totalAmount);
            }
        }
        Lead savedLead = saveLeadWithLeadNumberRetry(lead);

        // Kick off matching only after this transaction commits — @Async runs in another
        // thread and would otherwise often miss the newly inserted lead item (READ COMMITTED).
        List<Long> leadItemIds = savedLead.getItems().stream()
            .filter(item -> !Boolean.TRUE.equals(item.getIsDeleted()))
            .map(LeadItem::getLeadItemId)
            .toList();
        runAfterCommit(() -> {
            for (Long leadItemId : leadItemIds) {
                leadSupplierMatchingService.matchLeadItemWithSuppliers(leadItemId);
            }
        });

        return CreateLeadResponse.builder().leadId(savedLead.getLeadId())
            .leadNumber(savedLead.getLeadNumber())
            .status(savedLead.getLeadStatus().name())
            .message("Lead created successfully")
            .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AdminLeadDetailsResponse> getAllLeadsForAdmin(LeadStatus status, Pageable pageable) {
        Page<Lead> page = status != null
            ? leadRepository.findByLeadStatusAndIsDeletedFalseOrderByCreatedDateDesc(status, pageable)
            : leadRepository.findByIsDeletedFalseOrderByCreatedDateDesc(pageable);
        return page.map(lead -> LeadDataMapper.mapAdminLeadToResponseDTO(lead, false));
    }

    @Override
    @Transactional(readOnly = true)
    public AdminLeadDetailsResponse getLeadAdminDetails(Long leadId) {
        Lead lead = leadRepository.findByLeadIdAndIsDeletedFalse(leadId)
            .orElseThrow(() -> new NoSuchElementException("Lead not found: " + leadId));
        AdminLeadDetailsResponse response = LeadDataMapper.mapAdminLeadToResponseDTO(lead, true);
        response.setSupplierQuoteCount(supplierQuoteItemRepository.countByLeadId(leadId));
        return response;
    }

    @Override
    @Transactional
    public MatchActionResponse qualifyLead(Long leadId) {
        Lead lead = leadRepository.findById(leadId)
            .orElseThrow(() -> new NoSuchElementException("Lead not found: " + leadId));
        if (lead.getLeadStatus() == LeadStatus.CANCELLED || lead.getLeadStatus() == LeadStatus.EXPIRED) {
            throw new IllegalStateException("Cannot qualify a " + lead.getLeadStatus() + " lead");
        }
        lead.setLeadStatus(LeadStatus.QUALIFIED);
        leadRepository.save(lead);

        List<MatchItemResult> itemResults = new ArrayList<>();
        int skippedAlreadyMatched = 0;
        if (lead.getItems() != null) {
            for (LeadItem item : lead.getItems()) {
                if (Boolean.TRUE.equals(item.getIsDeleted())) {
                    continue;
                }
                // Idempotent qualify: do not re-run matching once a round has started
                // (avoids accidental round-2 brand/qty relax on repeated qualify clicks).
                if (item.getMatchRound() != null && item.getMatchRound() > 0) {
                    skippedAlreadyMatched++;
                    itemResults.add(MatchItemResult.builder()
                        .leadItemId(item.getLeadItemId())
                        .mappedCount(0)
                        .matchRound(Optional.ofNullable(item.getMatchRound()).orElse(0))
                        .geoRing(item.getCurrentGeoRing())
                        .brandRelaxed(Boolean.TRUE.equals(item.getBrandPreferenceRelaxed()))
                        .matchingStopped(Boolean.TRUE.equals(item.getMatchingStopped()))
                        .matchingStopReason(item.getMatchingStopReason())
                        .message("Already matched; use expand-match to widen search")
                        .build());
                    continue;
                }
                LeadSupplierMatchingService.MatchResult result =
                    leadSupplierMatchingService.matchLeadItemSynchronously(item.getLeadItemId(), false);
                itemResults.add(MatchItemResult.builder()
                    .leadItemId(item.getLeadItemId())
                    .mappedCount(result.mappedCount())
                    .matchRound(result.matchRound())
                    .geoRing(result.geoRing())
                    .brandRelaxed(result.brandRelaxed())
                    .matchingStopped(result.matchingStopped())
                    .matchingStopReason(result.matchingStopReason())
                    .message(result.message())
                    .build());
            }
        }

        String message = skippedAlreadyMatched > 0
            ? "Lead qualified; matching skipped for " + skippedAlreadyMatched
                + " already-matched item(s). Use expand-match to widen search."
            : "Lead qualified; matching completed for items";

        return MatchActionResponse.builder()
            .leadId(leadId)
            .leadStatus(LeadStatus.QUALIFIED.name())
            .message(message)
            .items(itemResults)
            .build();
    }

    @Override
    @Transactional
    public MatchActionResponse nonQualifyLead(Long leadId, NonQualifyRequest request) {
        Lead lead = leadRepository.findById(leadId)
            .orElseThrow(() -> new NoSuchElementException("Lead not found: " + leadId));

        String note = request != null ? StringUtils.trimToNull(request.getRemarks()) : null;
        if (note != null) {
            String stamped = "[Non-qualified] " + note;
            String existing = StringUtils.trimToNull(lead.getRemarks());
            lead.setRemarks(existing == null ? stamped : existing + "\n" + stamped);
        }

        lead.setLeadStatus(LeadStatus.NON_QUALIFIED);
        if (lead.getItems() != null) {
            for (LeadItem item : lead.getItems()) {
                if (!Boolean.TRUE.equals(item.getIsDeleted())) {
                    item.setMatchingStopped(true);
                    item.setMatchingStopReason(MatchingStopReason.NON_QUALIFIED);
                    leadItemRepository.save(item);
                }
            }
        }
        leadRepository.save(lead);
        return MatchActionResponse.builder()
            .leadId(leadId)
            .leadStatus(LeadStatus.NON_QUALIFIED.name())
            .message(note != null
                ? "Lead marked as non-qualified; matching stopped; remarks saved"
                : "Lead marked as non-qualified; matching stopped")
            .items(Collections.emptyList())
            .build();
    }

    @Override
    @Transactional
    public MatchActionResponse expandMatch(Long leadItemId) {
        LeadItem leadItem = leadItemRepository.findByLeadItemIdAndIsDeletedFalse(leadItemId)
            .orElseThrow(() -> new NoSuchElementException("Lead Item Not Found with id: " + leadItemId));
        Lead lead = leadItem.getLead();
        if (lead.getLeadStatus() != LeadStatus.QUALIFIED && lead.getLeadStatus() != LeadStatus.UNDER_NEGOTIATION) {
            throw new IllegalStateException(
                "Lead must be QUALIFIED before expand-match (current status: " + lead.getLeadStatus() + ")");
        }

        LeadSupplierMatchingService.MatchResult result =
            leadSupplierMatchingService.matchLeadItemSynchronously(leadItemId, true);

        return MatchActionResponse.builder()
            .leadId(lead.getLeadId())
            .leadStatus(lead.getLeadStatus().name())
            .message(result.message() != null ? result.message() : "Search expanded")
            .items(List.of(MatchItemResult.builder()
                .leadItemId(leadItemId)
                .mappedCount(result.mappedCount())
                .matchRound(result.matchRound())
                .geoRing(result.geoRing())
                .brandRelaxed(result.brandRelaxed())
                .matchingStopped(result.matchingStopped())
                .matchingStopReason(result.matchingStopReason())
                .message(result.message())
                .build()))
            .build();
    }

    @Override
    @Transactional
    public MatchActionResponse assignSupplier(Long leadItemId, AssignSupplierRequest request) {
        if (request == null || request.getSupplierEquipmentId() == null) {
            throw new IllegalArgumentException("supplierEquipmentId is required");
        }
        LeadItem leadItem = leadItemRepository.findByLeadItemIdAndIsDeletedFalse(leadItemId)
            .orElseThrow(() -> new NoSuchElementException("Lead Item Not Found with id: " + leadItemId));
        SupplierEquipment equipment = supplierEquipmentRepository.findById(request.getSupplierEquipmentId())
            .orElseThrow(() -> new NoSuchElementException(
                "Supplier equipment not found: " + request.getSupplierEquipmentId()));

        Set<Long> existing = Optional.ofNullable(leadItemMappingRepository.findByLeadItem(leadItem))
            .orElse(Set.of())
            .stream()
            .map(m -> m.getSupplierEquipment().getEquipmentId())
            .collect(Collectors.toSet());
        if (existing.contains(equipment.getEquipmentId())) {
            return MatchActionResponse.builder()
                .leadId(leadItem.getLead().getLeadId())
                .leadStatus(leadItem.getLead().getLeadStatus() != null
                    ? leadItem.getLead().getLeadStatus().name() : null)
                .message("Supplier equipment already mapped to this lead item")
                .items(List.of(MatchItemResult.builder()
                    .leadItemId(leadItemId)
                    .mappedCount(0)
                    .matchRound(Optional.ofNullable(leadItem.getMatchRound()).orElse(0))
                    .geoRing(leadItem.getCurrentGeoRing())
                    .brandRelaxed(Boolean.TRUE.equals(leadItem.getBrandPreferenceRelaxed()))
                    .matchingStopped(Boolean.TRUE.equals(leadItem.getMatchingStopped()))
                    .matchingStopReason(leadItem.getMatchingStopReason())
                    .message("Supplier equipment already mapped to this lead item")
                    .build()))
                .build();
        }

        // Ops assign is separate from automated match rounds — do not advance matchRound / lastMatchedAt.
        LocalDateTime now = LocalDateTime.now();
        LeadItemMapping mapping = new LeadItemMapping();
        mapping.setLeadItem(leadItem);
        mapping.setSupplierEquipment(equipment);
        mapping.setIsMatched(true);
        mapping.setMatchedDate(now);
        mapping.setNotifiedAt(now);
        mapping.setMatchRound(null); // null = ops-assigned, not an automated round
        mapping.setGeoRing(Optional.ofNullable(leadItem.getCurrentGeoRing()).orElse(GeoRing.NATIONAL));
        mapping.setMatchScore(0);
        leadItemMappingRepository.save(mapping);

        if (leadItem.getItemStatus() == ItemStatus.REQUESTED) {
            leadItem.setItemStatus(ItemStatus.MATCHED);
        }
        leadItemRepository.save(leadItem);

        return MatchActionResponse.builder()
            .leadId(leadItem.getLead().getLeadId())
            .leadStatus(leadItem.getLead().getLeadStatus() != null
                ? leadItem.getLead().getLeadStatus().name() : null)
            .message("Supplier assigned by ops (automated match round unchanged)")
            .items(List.of(MatchItemResult.builder()
                .leadItemId(leadItemId)
                .mappedCount(1)
                .matchRound(Optional.ofNullable(leadItem.getMatchRound()).orElse(0))
                .geoRing(mapping.getGeoRing())
                .brandRelaxed(Boolean.TRUE.equals(leadItem.getBrandPreferenceRelaxed()))
                .matchingStopped(Boolean.TRUE.equals(leadItem.getMatchingStopped()))
                .matchingStopReason(leadItem.getMatchingStopReason())
                .message("Supplier assigned by ops; system park unchanged")
                .build()))
            .build();
    }

    @Override
    @Transactional
    public void onSupplierQuoteSubmitted(Long leadItemId) {
        LeadItem leadItem = leadItemRepository.findById(leadItemId).orElse(null);
        if (leadItem == null) {
            return;
        }
        // Submitted quotes never park auto-matching.
        if (leadItem.getItemStatus() == ItemStatus.MATCHED
            || leadItem.getItemStatus() == ItemStatus.REQUESTED) {
            leadItem.setItemStatus(ItemStatus.QUOTED);
            leadItemRepository.save(leadItem);
        }
    }

    @Override
    @Transactional
    public void onSupplierQuoteAccepted(Long leadItemId) {
        LeadItem leadItem = leadItemRepository.findById(leadItemId).orElse(null);
        if (leadItem == null) {
            return;
        }
        leadSupplierMatchingService.parkMatchingOnQuoteAccepted(leadItem);
    }

    @Override
    @Transactional
    public CreateLeadResponse updateLeadByAdmin(Long leadId, CreateLeadRequest request) {
        Lead lead = leadRepository.findByLeadIdAndIsDeletedFalse(leadId)
            .orElseThrow(() -> new NoSuchElementException("Lead not found: " + leadId));
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("At least one lead item is required");
        }

        updateLeadUser(lead.getUser(), request);
        LeadDataMapper.applyLeadFields(lead, request, false);

        Address jobsite = lead.getJobsiteAddress();
        Address billing = lead.getBillingAddress();
        String oldPincode = jobsite != null ? jobsite.getPincode() : null;
        String oldCity = jobsite != null ? jobsite.getCity() : null;
        String oldState = jobsite != null ? jobsite.getState() : null;

        if (jobsite == null) {
            jobsite = LeadDataMapper.mapAddressRequestToAddress(request.getJobsiteAddress(), AddressType.JOBSITE);
            lead.setJobsiteAddress(jobsite);
        } else {
            LeadDataMapper.applyAddressFields(jobsite, request.getJobsiteAddress());
        }

        AddressRequest billingRequest = request.isSameBillAddress()
            ? request.getJobsiteAddress()
            : request.getBillingAddress();
        if (billingRequest == null) {
            billingRequest = request.getJobsiteAddress();
        }
        if (billing == null) {
            billing = LeadDataMapper.mapAddressRequestToAddress(
                billingRequest,
                AddressType.BILLING);
            lead.setBillingAddress(billing);
        } else {
            LeadDataMapper.applyAddressFields(billing, billingRequest);
        }
        addressRepository.saveAll(List.of(jobsite, billing));

        boolean jobsiteMatchChanged = !Objects.equals(oldPincode, jobsite.getPincode())
            || !Objects.equals(oldCity, jobsite.getCity())
            || !Objects.equals(oldState, jobsite.getState());

        CreateLeadItemRequest itemRequest = request.getItems().get(0);
        LeadItem leadItem = resolveLeadItemForUpdate(lead, itemRequest);
        boolean itemMatchChanged = isMatchCriticalItemChange(leadItem, itemRequest);

        Product product = productRepo.findById(itemRequest.getProductId())
            .orElseThrow(() -> new NoSuchElementException("Product not found"));
        MasterEquipment masterEquipment = resolveMasterEquipment(product, itemRequest);
        LeadDataMapper.applyLeadItemFields(leadItem, itemRequest, product, masterEquipment, request);
        leadItemRepository.save(leadItem);
        leadRepository.save(lead);

        boolean shouldRematch = (jobsiteMatchChanged || itemMatchChanged)
            && isLeadRematchEligible(lead.getLeadStatus());
        if (shouldRematch) {
            // Keep existing supplier mappings; rematch only adds new ones (matcher skips duplicates).
            leadItem.setMatchingStopped(false);
            leadItem.setMatchingStopReason(null);
            leadItem.setMatchRound(0);
            leadItem.setCurrentGeoRing(GeoRing.PINCODE);
            leadItem.setBrandPreferenceRelaxed(false);
            leadItemRepository.save(leadItem);
            Long rematchItemId = leadItem.getLeadItemId();
            runAfterCommit(() -> leadSupplierMatchingService.rematchLeadItemKeepingMappings(rematchItemId));
        }

        return CreateLeadResponse.builder()
            .leadId(lead.getLeadId())
            .leadNumber(lead.getLeadNumber())
            .status(lead.getLeadStatus() != null ? lead.getLeadStatus().name() : null)
            .message(shouldRematch
                ? "Lead updated; rematch started (existing supplier mappings kept)"
                : "Lead updated successfully")
            .build();
    }

    @Override
    @Transactional
    public void hardDeleteLeadByAdmin(Long leadId) {
        if (!leadRepository.existsById(leadId)) {
            throw new NoSuchElementException("Lead not found: " + leadId);
        }

        long quoteCount = supplierQuoteItemRepository.countByLeadId(leadId);
        if (quoteCount > 0) {
            throw new IllegalStateException(
                "Cannot hard-delete a lead after supplier quotes are submitted ("
                    + quoteCount + "). Use non-qualify instead.");
        }

        // Delete dependents first to avoid FK violations (quotes have no cascade from lead item).
        supplierQuoteItemRepository.deleteByLeadId(leadId);
        leadItemMappingRepository.deleteByLeadId(leadId);
        leadPaymentRepository.deleteByLeadId(leadId);
        leadItemRepository.deleteByLeadId(leadId);
        // Use deleteById after bulk deletes — persistence context was cleared by @Modifying queries.
        leadRepository.deleteById(leadId);
    }

    /**
     * Allocates {@code LD-YYYYMMDD-NNN} using Asia/Kolkata calendar day + daily sequence.
     */
    private String nextLeadNumber() {
        String datePart = LocalDate.now(ZoneId.of(LeadConstants.LEAD_NUMBER_ZONE))
            .format(DateTimeFormatter.BASIC_ISO_DATE);
        String prefix = LeadConstants.LD + datePart + "-";
        int nextSeq = 1;
        Optional<String> maxNumber = leadRepository.findMaxLeadNumberByPrefix(prefix);
        if (maxNumber.isPresent()) {
            String current = maxNumber.get();
            String seqPart = current.substring(prefix.length());
            try {
                nextSeq = Integer.parseInt(seqPart) + 1;
            } catch (NumberFormatException ignored) {
                nextSeq = 1;
            }
        }
        return prefix + String.format("%03d", nextSeq);
    }

    private Lead saveLeadWithLeadNumberRetry(Lead lead) {
        // Unique lead_number is the safety net for rare same-day races.
        // Retry inside the same transaction is not reliable (session marked rollback-only),
        // so allocate once; caller can retry the request if a conflict surfaces.
        if (StringUtils.isBlank(lead.getLeadNumber())) {
            lead.setLeadNumber(nextLeadNumber());
        }
        return leadRepository.save(lead);
    }

    private LeadItem resolveLeadItemForUpdate(Lead lead, CreateLeadItemRequest itemRequest) {
        if (itemRequest.getLeadItemId() != null) {
            LeadItem existing = leadItemRepository.findByLeadItemIdAndIsDeletedFalse(itemRequest.getLeadItemId())
                .orElseThrow(() -> new NoSuchElementException(
                    "Lead item not found: " + itemRequest.getLeadItemId()));
            if (existing.getLead() == null || existing.getLead().getLeadId() != lead.getLeadId()) {
                throw new IllegalArgumentException("Lead item does not belong to this lead");
            }
            return existing;
        }
        if (lead.getItems() != null) {
            Optional<LeadItem> first = lead.getItems().stream()
                .filter(item -> !Boolean.TRUE.equals(item.getIsDeleted()))
                .findFirst();
            if (first.isPresent()) {
                return first.get();
            }
        }
        LeadItem created = new LeadItem();
        created.setLead(lead);
        if (lead.getItems() == null) {
            lead.setItems(new ArrayList<>());
        }
        lead.getItems().add(created);
        return created;
    }

    private boolean isMatchCriticalItemChange(LeadItem current, CreateLeadItemRequest request) {
        Long currentProductId = current.getProduct() != null ? current.getProduct().getId() : null;
        if (!Objects.equals(currentProductId, request.getProductId())) {
            return true;
        }
        if (!Objects.equals(current.getQuantity(), request.getQuantity())) {
            return true;
        }
        if (!Objects.equals(current.getExactCapacity(), request.getExactCapacity())) {
            return true;
        }
        String currentUnit = current.getExactCapacityUnit() != null
            ? current.getExactCapacityUnit().name() : null;
        String requestUnit = StringUtils.trimToNull(request.getExactCapacityUnit());
        if (requestUnit != null) {
            requestUnit = requestUnit.toUpperCase();
        }
        if (!Objects.equals(currentUnit, requestUnit)
            && (current.getExactCapacity() != null || request.getExactCapacity() != null)) {
            return true;
        }
        if (!Objects.equals(
            StringUtils.trimToNull(current.getPreferredBrand()),
            StringUtils.trimToNull(request.getPreferredBrand()))) {
            return true;
        }
        if (!Objects.equals(
            StringUtils.trimToNull(current.getPreferredModel()),
            StringUtils.trimToNull(request.getPreferredModel()))) {
            return true;
        }
        return false;
    }

    private boolean isLeadRematchEligible(LeadStatus status) {
        return status == LeadStatus.QUALIFIED || status == LeadStatus.UNDER_NEGOTIATION;
    }

    private void updateLeadUser(User user, CreateLeadRequest request) {
        if (user == null) {
            return;
        }
        user.setEmail(request.getEmail());
        user.setFullName(request.getFirstName()
            + (StringUtils.isNotBlank(request.getLastName()) ? " " + request.getLastName() : StringUtils.EMPTY));
        if (StringUtils.isNotBlank(request.getCompanyName())) {
            user.setBusinessName(request.getCompanyName().trim());
        }
        if (StringUtils.isNotBlank(request.getMobile())
            && !Objects.equals(user.getPhoneNumber(), request.getMobile())) {
            Optional<User> existing = userRepo.getUserByPhoneNumber(request.getMobile());
            if (existing.isPresent() && existing.get().getUserId() != user.getUserId()) {
                throw new IllegalArgumentException("Mobile number already belongs to another user");
            }
            user.setPhoneNumber(request.getMobile());
        }
        userRepo.save(user);
    }

    private User createUserIfNotExists(CreateLeadRequest request) {
        return userRepo.getUserByPhoneNumber(request.getMobile()).orElseGet(() -> {
            User user = new User();
            user.setPhoneNumber(request.getMobile());
            user.setEmail(request.getEmail());
            user.setFullName(request.getFirstName()
                + (StringUtils.isNotBlank(request.getLastName()) ? " " + request.getLastName() : StringUtils.EMPTY));
            if (StringUtils.isNotBlank(request.getCompanyName())) {
                user.setBusinessName(request.getCompanyName().trim());
            }
            user.setRoles(Set.of(UserRole.RENTER));
            return userRepo.save(user);
        });
    }

    private LeadItem createLeadItem(Lead lead, CreateLeadItemRequest request, CreateLeadRequest createLeadRequest) {
        Product product = productRepo.findById(request.getProductId())
            .orElseThrow(() -> new NoSuchElementException("Product not found"));
        MasterEquipment masterEquipment = resolveMasterEquipment(product, request);
        return LeadDataMapper.mapToLeadItem(lead, request, product, masterEquipment, createLeadRequest);
    }

    /**
     * When preferredBrand/preferredModel uniquely match one master under the product,
     * link it on LeadItem for round-1 ID matching. Preferences themselves stay as sent.
     */
    private MasterEquipment resolveMasterEquipment(Product product, CreateLeadItemRequest request) {
        String preferredBrand = StringUtils.trimToNull(request.getPreferredBrand());
        String preferredModel = StringUtils.trimToNull(request.getPreferredModel());
        if (preferredBrand == null && preferredModel == null) {
            return null;
        }

        List<MasterEquipment> matches = masterEquipmentRepository.findByProduct(product).stream()
            .filter(me -> matchingGeoHelper.matchesBrandPreference(preferredBrand, preferredModel, me))
            .toList();
        if (matches.size() == 1) {
            return matches.get(0);
        }
        return null;
    }

    private void runAfterCommit(Runnable action) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    action.run();
                }
            });
        } else {
            action.run();
        }
    }
}
