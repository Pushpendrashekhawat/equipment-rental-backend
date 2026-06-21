package com.bidforsure.tools.lead.service;

import com.bidforsure.tools.enums.AddressType;
import com.bidforsure.tools.lead.dtos.*;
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
import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.supplier.repositories.SupplierRepository;
import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.users.repositories.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class LeadServiceImpl implements LeadService {

    private final LeadItemRepository leadItemRepository;
    private final LeadRepository leadRepository;
    private final ProductRepo productRepo;
    private final MasterEquipmentRepository masterEquipmentRepository;
    private final LeadItemMappingRepository leadItemMappingRepository;
    private final SupplierRepository supplierRepository;
    private final LeadPaymentRepository leadPaymentRepository;
    private final RazorpayService razorpayService;
    private final UserRepo userRepo;
    private final AddressRepository addressRepository;
    private final LeadSupplierMatchingService leadSupplierMatchingService;

    @Override
    @Transactional(readOnly = true)
    public Page<LeadListingResponseDTO> getAllLeads(Pageable pageable) {
        return leadItemRepository.findByIsDeletedFalseOrderByCreatedDateDesc(pageable)
            .map(LeadDataMapper::mapLeadItemToResponseDTO);
    }

    @Transactional(readOnly = true)
    @Override
    public LeadItemDetailsResponseDTO getLeadItemDetails(Long leadItemId, boolean isMyLeadItem) {
        LeadItem leadItem = leadItemRepository.findByLeadItemIdAndIsDeletedFalse(leadItemId).orElseThrow(() -> new NoSuchElementException("Lead Item Not Found with id: " + leadItemId));
        return isMyLeadItem ? LeadDataMapper.mapLeadItemDetailsToMyLeadDetailsResponseDTO(leadItem) : LeadDataMapper.mapLeadItemDetailsToResponseDTO(leadItem);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LeadListingResponseDTO> getSupplierLeads(User user, Pageable pageable) {
        Supplier supplier = supplierRepository.findByUser(user).orElseThrow(() -> new RuntimeException("Supplier not found"));
        return leadItemMappingRepository.findBySupplierEquipment_Supplier(supplier, pageable)
            .map(LeadItemMapping::getLeadItem)
            .map(LeadDataMapper::mapLeadItemToResponseDTO);
    }

    @Transactional
    @Override
    public CreateLeadResponse createLead(User user, CreateLeadRequest request) {
        LeadDataMapper.mapToUser(user,request);
        userRepo.save(user);
        Address jobsiteAddress = LeadDataMapper.mapAddressRequestToAddress(request.getJobsiteAddress(), AddressType.JOBSITE);
        Address billingAddress;
        if (request.isSameBillAddress()) {
            billingAddress = LeadDataMapper.mapAddressRequestToAddress(request.getJobsiteAddress(), AddressType.BILLING);;
        } else {
            billingAddress = LeadDataMapper.mapAddressRequestToAddress(request.getBillingAddress(), AddressType.BILLING);
        }
        addressRepository.saveAll(List.of(jobsiteAddress, billingAddress));
        Lead lead = LeadDataMapper.mapCreateLeadRequestToLead(user, request, jobsiteAddress, billingAddress);
        List<LeadItem> leadItems = request.getItems().stream().map(itemRequest -> createLeadItem(lead, itemRequest, user.getEmail())).toList();
        lead.setItems(leadItems);
        Lead savedLead = leadRepository.save(lead);
        LeadPayment leadPayment = leadPaymentRepository.save(LeadDataMapper.mapToLeadPaymentInitialValues(savedLead, request));
        razorpayService.createPaymentLink(savedLead, leadPayment);

        // Asynchronously match lead items with suppliers (runs in background)
        for (LeadItem leadItem : leadItems) {
            leadSupplierMatchingService.matchLeadItemWithSuppliers(leadItem);
        }

        return CreateLeadResponse.builder().leadId(savedLead.getLeadId())
            .leadNumber(savedLead.getLeadNumber())
            .bankReferenceId(leadPayment.getTransactionId())
            .bankPaymentLink(leadPayment.getBankPaymentLink())
            .status(savedLead.getLeadStatus().name())
            .message("Lead created successfully")
            .build();
    }

    private LeadItem createLeadItem(Lead lead, CreateLeadItemRequest request, String userEmail) {
        Product product = productRepo.findById(request.getProductId()).orElseThrow(() -> new NoSuchElementException("Product not found"));
        MasterEquipment masterEquipment = null;
        if (request.getMasterEquipmentId() != null) {
            masterEquipment = masterEquipmentRepository.findById(request.getMasterEquipmentId()).orElseThrow(() -> new NoSuchElementException("Master equipment not found"));
        }
        return LeadDataMapper.mapToLeadItem(lead, request, userEmail, product, masterEquipment);
    }
}
