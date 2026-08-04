package com.bidforsure.tools.lead.service;

import com.bidforsure.tools.enums.AddressType;
import com.bidforsure.tools.lead.dtos.*;
import com.bidforsure.tools.lead.enums.GeoRing;
import com.bidforsure.tools.lead.enums.ItemStatus;
import com.bidforsure.tools.lead.enums.LeadStatus;
import com.bidforsure.tools.lead.mapper.LeadDataMapper;
import com.bidforsure.tools.lead.models.Lead;
import com.bidforsure.tools.lead.models.LeadItem;
import com.bidforsure.tools.lead.models.LeadItemMapping;
import com.bidforsure.tools.lead.models.LeadPayment;
import com.bidforsure.tools.lead.repositories.LeadItemMappingRepository;
import com.bidforsure.tools.lead.repositories.LeadItemRepository;
import com.bidforsure.tools.lead.repositories.LeadPaymentRepository;
import com.bidforsure.tools.lead.repositories.LeadRepository;
import com.bidforsure.tools.payments.RazorpayService;
import com.bidforsure.tools.products.models.MasterEquipment;
import com.bidforsure.tools.products.models.Product;
import com.bidforsure.tools.products.repositories.MasterEquipmentRepository;
import com.bidforsure.tools.products.repositories.ProductRepo;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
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
    private final RazorpayService razorpayService;
    private final UserRepo userRepo;
    private final AddressRepository addressRepository;
    private final LeadSupplierMatchingService leadSupplierMatchingService;

    @Override
    @Transactional(readOnly = true)
    public Page<LeadListingResponseDTO> getAllLeads(Pageable pageable) {
        return leadItemRepository.findByIsDeletedFalseAndLeadLeadStatusAndLeadIsDeletedFalseOrderByCreatedDateDesc(LeadStatus.QUALIFIED, pageable)
            .map(LeadDataMapper::mapLeadItemToResponseDTO);
    }

    @Transactional(readOnly = true)
    @Override
    public LeadItemDetailsResponseDTO getLeadItemDetails(Long leadItemId, boolean isMyLeadItem) {
        LeadItem leadItem = leadItemRepository.findByLeadItemIdAndIsDeletedFalse(leadItemId)
            .orElseThrow(() -> new NoSuchElementException("Lead Item Not Found with id: " + leadItemId));
        return isMyLeadItem
            ? LeadDataMapper.mapLeadItemDetailsToMyLeadDetailsResponseDTO(leadItem)
            : LeadDataMapper.mapLeadItemDetailsToResponseDTO(leadItem);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LeadListingResponseDTO> getSupplierLeads(User user, Pageable pageable) {
        Supplier supplier = supplierRepository.findByUser(user)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));
        return leadItemMappingRepository.findBySupplierEquipment_Supplier(supplier, pageable)
            .map(LeadItemMapping::getLeadItem)
            .map(LeadDataMapper::mapLeadItemToResponseDTO);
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
        Lead lead = LeadDataMapper.mapCreateLeadRequestToLead(user, request, jobsiteAddress, billingAddress);
        List<LeadItem> leadItems = request.getItems().stream()
            .map(itemRequest -> createLeadItem(lead, itemRequest, request))
            .toList();
        lead.setItems(leadItems);
        Lead savedLead = leadRepository.save(lead);
        LeadPayment leadPayment = leadPaymentRepository.save(LeadDataMapper.mapToLeadPaymentInitialValues(savedLead, request));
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
        Lead lead = LeadDataMapper.mapCreateLeadRequestToLead(renterUser, request, jobsiteAddress, billingAddress);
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
            return rentalAmount * leadItem.getRentalDays();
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
        Lead savedLead = leadRepository.save(lead);

        // Admin create already QUALIFIED — kick off matching for each item.
        for (LeadItem leadItem : savedLead.getItems()) {
            if (!Boolean.TRUE.equals(leadItem.getIsDeleted())) {
                leadSupplierMatchingService.matchLeadItemWithSuppliers(leadItem);
            }
        }

        return CreateLeadResponse.builder().leadId(savedLead.getLeadId())
            .leadNumber(savedLead.getLeadNumber())
            .status(savedLead.getLeadStatus().name())
            .message("Lead created successfully")
            .build();
    }

    @Override
    @Transactional
    public Page<AdminLeadDetailsResponse> getAllAdminCreatedLeads(Pageable pageable) {
        return leadRepository.findByAdminCreatedTrueAndVerifiedTrueAndIsDeletedFalse(pageable)
            .map(LeadDataMapper::mapAdminLeadToResponseDTO);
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

        int totalMapped = 0;
        int lastRound = 0;
        GeoRing lastRing = null;
        boolean brandRelaxed = false;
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
                    lastRound = Math.max(lastRound, item.getMatchRound());
                    if (item.getCurrentGeoRing() != null) {
                        lastRing = item.getCurrentGeoRing();
                    }
                    brandRelaxed = brandRelaxed || Boolean.TRUE.equals(item.getBrandPreferenceRelaxed());
                    continue;
                }
                LeadSupplierMatchingService.MatchResult result =
                    leadSupplierMatchingService.matchLeadItemSynchronously(item.getLeadItemId(), false);
                totalMapped += result.mappedCount();
                lastRound = Math.max(lastRound, result.matchRound());
                if (result.geoRing() != null) {
                    lastRing = result.geoRing();
                }
                brandRelaxed = brandRelaxed || result.brandRelaxed();
            }
        }

        String message = skippedAlreadyMatched > 0
            ? "Lead qualified; matching skipped for " + skippedAlreadyMatched
                + " already-matched item(s). Use expand-match to widen search."
            : "Lead qualified; matching completed for items";

        return MatchActionResponse.builder()
            .leadId(leadId)
            .leadStatus(LeadStatus.QUALIFIED.name())
            .mappedCount(totalMapped)
            .matchRound(lastRound)
            .geoRing(lastRing)
            .brandRelaxed(brandRelaxed)
            .message(message)
            .build();
    }

    @Override
    @Transactional
    public MatchActionResponse expandMatch(Long leadItemId) {
        LeadItem leadItem = leadItemRepository.findByLeadItemIdAndIsDeletedFalse(leadItemId)
            .orElseThrow(() -> new NoSuchElementException("Lead Item Not Found with id: " + leadItemId));
        Lead lead = leadItem.getLead();
        if (lead.getLeadStatus() != LeadStatus.QUALIFIED && lead.getLeadStatus() != LeadStatus.UNDER_NEGOTIATION) {
            // Allow ops expand by auto-qualifying if still NEW
            if (lead.getLeadStatus() == LeadStatus.NEW) {
                lead.setLeadStatus(LeadStatus.QUALIFIED);
                leadRepository.save(lead);
            } else {
                throw new IllegalStateException("Lead must be QUALIFIED to expand matching");
            }
        }

        LeadSupplierMatchingService.MatchResult result =
            leadSupplierMatchingService.matchLeadItemSynchronously(leadItemId, true);

        return MatchActionResponse.builder()
            .leadId(lead.getLeadId())
            .leadItemId(leadItemId)
            .leadStatus(lead.getLeadStatus().name())
            .mappedCount(result.mappedCount())
            .matchRound(result.matchRound())
            .geoRing(result.geoRing())
            .brandRelaxed(result.brandRelaxed())
            .message(result.message() != null ? result.message() : "Search expanded")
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
                .leadItemId(leadItemId)
                .mappedCount(0)
                .message("Supplier equipment already mapped to this lead item")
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
            .leadItemId(leadItemId)
            .mappedCount(1)
            .matchRound(Optional.ofNullable(leadItem.getMatchRound()).orElse(0))
            .geoRing(mapping.getGeoRing())
            .message("Supplier assigned by ops (automated match round unchanged)")
            .build();
    }

    @Override
    @Transactional
    public void onSupplierQuoteSubmitted(Long leadItemId) {
        LeadItem leadItem = leadItemRepository.findById(leadItemId).orElse(null);
        if (leadItem == null) {
            return;
        }
        leadSupplierMatchingService.refreshMatchingStoppedFromQuotes(leadItem);
        if (Boolean.TRUE.equals(leadItem.getMatchingStopped())
            && leadItem.getItemStatus() == ItemStatus.MATCHED) {
            leadItem.setItemStatus(ItemStatus.QUOTED);
            leadItemRepository.save(leadItem);
        }
    }

    private User createUserIfNotExists(CreateLeadRequest request) {
        return userRepo.getUserByPhoneNumber(request.getMobile()).orElseGet(() -> {
            User user = new User();
            user.setPhoneNumber(request.getMobile());
            user.setEmail(request.getEmail());
            user.setFullName(request.getFirstName()
                + (StringUtils.isNotBlank(request.getLastName()) ? " " + request.getLastName() : StringUtils.EMPTY));
            user.setRoles(Set.of(UserRole.RENTER));
            return userRepo.save(user);
        });
    }

    private LeadItem createLeadItem(Lead lead, CreateLeadItemRequest request, CreateLeadRequest createLeadRequest) {
        Product product = productRepo.findById(request.getProductId())
            .orElseThrow(() -> new NoSuchElementException("Product not found"));
        MasterEquipment masterEquipment = null;
        if (request.getMasterEquipmentId() != null) {
            masterEquipment = masterEquipmentRepository.findById(request.getMasterEquipmentId())
                .orElseThrow(() -> new NoSuchElementException("Master equipment not found"));
        }
        return LeadDataMapper.mapToLeadItem(lead, request, product, masterEquipment, createLeadRequest);
    }
}
