package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.constant.AppConstant;
import com.bidforsure.tools.lead.models.Lead;
import com.bidforsure.tools.lead.models.LeadItem;
import com.bidforsure.tools.lead.repositories.LeadItemRepository;
import com.bidforsure.tools.settings.models.Address;
import com.bidforsure.tools.smsGateway.EmailService;
import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.supplier.models.SupplierLeadEnquiry;
import com.bidforsure.tools.supplier.repositories.SupplierLeadEnquiryRepository;
import com.bidforsure.tools.supplier.repositories.SupplierRepository;
import com.bidforsure.tools.users.models.User;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class SupplierLeadEnquiryServiceImpl implements SupplierLeadEnquiryService {
    private final SupplierLeadEnquiryRepository enquiryRepository;
    private final LeadItemRepository leadItemRepository;
    private final EmailService emailService;
    private final SupplierRepository supplierRepository;

    @Getter
    @Value("${app.mail.siteName}")
    private String siteName;

    @Getter
    @Value("${app.mail.supplierPortal}")
    private String supplierPortal;

    public SupplierLeadEnquiryServiceImpl(SupplierLeadEnquiryRepository enquiryRepository, LeadItemRepository leadItemRepository, EmailService emailService, SupplierRepository supplierRepository) {
        this.enquiryRepository = enquiryRepository;
        this.leadItemRepository = leadItemRepository;
        this.emailService = emailService;
        this.supplierRepository = supplierRepository;
    }

    @Transactional
    @Override
    public String createEnquiry(Long leadItemId, User user) {
        Supplier supplier = supplierRepository.findByUser(user).orElseThrow(() -> new RuntimeException("Supplier not found"));
        LeadItem leadItem = leadItemRepository.findById(leadItemId).orElseThrow(() -> new RuntimeException("Lead item not found"));
        if (enquiryRepository.existsBySupplierAndLeadItem(supplier, leadItem)) {
            return "Enquiry already exists for this supplier and lead item";
        }
        SupplierLeadEnquiry enquiry = new SupplierLeadEnquiry();
        enquiry.setSupplier(supplier);
        enquiry.setLeadItem(leadItem);
        SupplierLeadEnquiry savedEnquiry = enquiryRepository.save(enquiry);
        notifyAdminOfSupplierEnquiry( savedEnquiry, leadItem, supplier);
        return "Enquiry created successfully";
    }

    @Transactional
    @Override
    public boolean isEnquiryAlreadySent(Long leadItemId, User user) {
        Supplier supplier = supplierRepository.findByUser(user).orElseThrow(() -> new RuntimeException("Supplier not found"));
        LeadItem leadItem = leadItemRepository.findById(leadItemId).orElseThrow(() -> new RuntimeException("Lead item not found"));
        return enquiryRepository.existsBySupplierAndLeadItem(supplier, leadItem);
    }

    private void notifyAdminOfSupplierEnquiry(SupplierLeadEnquiry enquiry, LeadItem leadItem, Supplier supplier) {

        try {
            String adminTo = emailService.getAdminEmail();
            if (adminTo == null || adminTo.isBlank() || "change-me".equalsIgnoreCase(adminTo.trim())) {
                log.warn("Skipping admin supplier enquiry email: admin email is not configured");
                return;
            }
            Lead lead = leadItem.getLead();
            User supplierUser = supplier.getUser();
            Map<String, Object> mailData = new HashMap<>();
            // Lead details
            mailData.put("leadNumber", lead != null && lead.getLeadNumber() != null ? lead.getLeadNumber() : "-");
            mailData.put("leadItemId", leadItem.getLeadItemId());
            mailData.put("productName", leadItem.getProduct() != null && leadItem.getProduct().getName() != null ? leadItem.getProduct().getName() : AppConstant.DEFAULT_PRODUCT_NAME);
            mailData.put("leadQuantity", leadItem.getQuantity());
            mailData.put("rentalStartDate", leadItem.getRentalStartDate());
            mailData.put("rentalEndDate", leadItem.getRentalEndDate());
            mailData.put("leadStatus", lead != null && lead.getLeadStatus() != null ? lead.getLeadStatus().name() : "-");
            mailData.put("siteName", siteName);
            // Jobsite
            mailData.put("jobsiteLocation", getJobsiteLocation(lead));
            // Supplier details
            mailData.put("supplierId", supplier.getSupplierId());
            mailData.put("supplierBusinessName", supplier.getBusinessName() != null ? supplier.getBusinessName() : "-");
            mailData.put("supplierContactName", supplierUser != null && supplierUser.getFullName() != null ? supplierUser.getFullName() : "-");
            mailData.put("supplierPhone", supplierUser != null && supplierUser.getPhoneNumber() != null ? supplierUser.getPhoneNumber() : "-");
            mailData.put("supplierEmail", supplierUser != null && supplierUser.getEmail() != null ? supplierUser.getEmail() : "-");
            mailData.put("supplierVerificationStatus", supplier.getVerificationStatus() != null ? supplier.getVerificationStatus().name() : "-");
            mailData.put("supplierPortal", supplierPortal);
            // Enquiry details
            mailData.put("enquiryId", enquiry.getId());
            mailData.put("enquiredAt", enquiry.getCreatedDate() != null ? enquiry.getCreatedDate() : LocalDateTime.now());
            String leadReference = lead != null && lead.getLeadNumber() != null ? lead.getLeadNumber() : String.valueOf(leadItem.getLeadItemId());
            String supplierName = supplier.getBusinessName() != null && !supplier.getBusinessName().isBlank() ? supplier.getBusinessName() : "Supplier #" + supplier.getSupplierId();
            String subject = AppConstant.NEW_SUPPLIER_ENQUIRY_SUBJECT + leadReference + ", Supplier - " + supplierName;
            boolean sent = emailService.sendMail(adminTo.trim(), subject, AppConstant.SUPPLIER_LEAD_ENQUIRY_TEMPLATE, mailData, null);
            if (!sent) {
                log.warn("supplier Lead enquiry email failed: enquiryId={}, leadItemId={}, supplierId={}", enquiry.getId(), leadItem.getLeadItemId(), supplier.getSupplierId());
            }

        } catch (Exception e) {
            log.error("Failed to send supplier Lead enquiry email: enquiryId={}, leadItemId={}, supplierId={}", enquiry != null ? enquiry.getId() : null, leadItem != null ? leadItem.getLeadItemId() : null, supplier != null ? supplier.getSupplierId() : null, e);
        }
    }

    private String getJobsiteLocation(Lead lead) {
        if (lead == null || lead.getJobsiteAddress() == null) {
            return "-";
        }
        Address address = lead.getJobsiteAddress();
        String city = address.getCity();
        String state = address.getState();
        String pincode = address.getPincode();
        StringBuilder location = new StringBuilder();
        if (city != null && !city.isBlank()) {
            location.append(city.trim());
        }
        if (state != null && !state.isBlank()) {
            if (!location.isEmpty()) {
                location.append(", ");
            }
            location.append(state.trim());
        }
        if (pincode != null && !pincode.isBlank()) {
            if (!location.isEmpty()) {
                location.append(" ");
            }
            location.append(pincode.trim());
        }
        return location.isEmpty() ? "-" : location.toString();
    }


}
