package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.constant.AppConstant;
import com.bidforsure.tools.exceptions.BadRequestException;
import com.bidforsure.tools.lead.dtos.LeadItemDetailsResponseDTO;
import com.bidforsure.tools.lead.enums.BidStatus;
import com.bidforsure.tools.lead.mapper.LeadDataMapper;
import com.bidforsure.tools.lead.models.Lead;
import com.bidforsure.tools.lead.models.LeadItem;
import com.bidforsure.tools.lead.models.LeadItemMapping;
import com.bidforsure.tools.lead.models.SupplierQuoteItem;
import com.bidforsure.tools.lead.repositories.LeadItemMappingRepository;
import com.bidforsure.tools.lead.repositories.LeadItemRepository;
import com.bidforsure.tools.lead.repositories.SupplierQuoteItemRepository;
import com.bidforsure.tools.lead.service.LeadService;
import com.bidforsure.tools.settings.models.Address;
import com.bidforsure.tools.smsGateway.EmailService;
import com.bidforsure.tools.supplier.dtos.SupplierQuoteRequest;
import com.bidforsure.tools.supplier.dtos.SupplierQuoteResponse;
import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.supplier.repositories.SupplierRepository;
import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.utils.DateTimeUtils;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@AllArgsConstructor
@Service
@Slf4j
public class SupplierQuoteServiceImpl implements SupplierQuoteService {
    private final SupplierQuoteItemRepository supplierQuoteItemRepository;
    private final LeadItemRepository leadItemRepository;
    private final SupplierRepository supplierRepository;
    private final LeadService leadService;
    private final EmailService emailService;
    private final LeadItemMappingRepository leadItemMappingRepository;

    @Transactional
    public void submitQuote(User user, SupplierQuoteRequest request) {
        Supplier supplier = supplierRepository.findByUser(user).orElseThrow(() -> new BadRequestException("Supplier not found"));
        supplierQuoteItemRepository.findByLeadItemLeadItemIdAndSupplierSupplierId(request.getLeadItemId(), supplier.getSupplierId()).ifPresent(q -> {
            throw new BadRequestException("Quote already submitted for this lead item.");
        });
        LeadItem leadItem = leadItemRepository.findById(request.getLeadItemId()).orElseThrow(() -> new BadRequestException("Lead item not found"));
        double subtotal = request.getQuantity() * request.getUnitRate();
        double discount = request.getDiscountOffered() != null ? request.getDiscountOffered() : 0;
        double gst = 0;
        double total = subtotal - discount + gst;
        SupplierQuoteItem quote = SupplierQuoteItem.builder()
            .leadItem(leadItem)
            .supplier(supplier)
            .quantity(request.getQuantity())
            .unitRate(request.getUnitRate())
            .lineSubtotal(subtotal)
            .gstAmount(gst)
            .lineTotal(total)
            .discountOffered(request.getDiscountOffered())
            .discountPercentage(request.getDiscountPercentage())
            .deliveryDays(request.getDeliveryDays())
            .paymentTerms(request.getPaymentTerms())
            .advancePercentage(request.getAdvancePercentage())
            .advanceAmount(request.getAdvanceAmount())
            .insuranceIncluded(request.getInsuranceIncluded())
            .maintenanceIncluded(request.getMaintenanceIncluded())
            .driverIncluded(request.getDriverIncluded())
            .additionalNotes(request.getAdditionalNotes())
            .expiryDate(request.getExpiryDate())
            .submittedDate(LocalDateTime.now())
            .bidStatus(BidStatus.QUOTED)
            .build();
        SupplierQuoteItem saved = supplierQuoteItemRepository.save(quote);
        leadService.onSupplierQuoteSubmitted(leadItem.getLeadItemId());
        notifyAdminOfQuote(saved, leadItem, supplier);
    }

    @Transactional(readOnly = true)
    public Page<SupplierQuoteResponse> getSupplierQuotes(User user, Pageable pageable) {
        Supplier supplier = supplierRepository.findByUser(user).orElseThrow(() -> new BadRequestException("Supplier not found"));
        Page<SupplierQuoteItem> quoteItems = supplierQuoteItemRepository.findBySupplier(supplier, pageable);
        return quoteItems.map(this::mapToResponse);
    }

    private SupplierQuoteResponse mapToResponse(SupplierQuoteItem quote) {
        LeadItemMapping leadItemMapping = leadItemMappingRepository.findByLeadItemAndSupplierEquipment_Supplier(quote.getLeadItem(), quote.getSupplier()).stream().findFirst().orElse(null);
        return SupplierQuoteResponse.builder()
            .supplierQuoteItemId(quote.getSupplierQuoteItemId())
            .leadItemId(quote.getLeadItem() != null ? quote.getLeadItem().getLeadItemId() : null)
            .supplierId(quote.getSupplier() != null ? quote.getSupplier().getSupplierId() : null)
            .quantity(quote.getQuantity())
            .unitRate(quote.getUnitRate())
            .lineSubtotal(quote.getLineSubtotal())
            .gstAmount(quote.getGstAmount())
            .lineTotal(quote.getLineTotal())
            .discountOffered(quote.getDiscountOffered())
            .discountPercentage(quote.getDiscountPercentage())
            .deliveryDays(quote.getDeliveryDays())
            .paymentTerms(quote.getPaymentTerms())
            .advancePercentage(quote.getAdvancePercentage())
            .advanceAmount(quote.getAdvanceAmount())
            .insuranceIncluded(quote.getInsuranceIncluded())
            .maintenanceIncluded(quote.getMaintenanceIncluded())
            .driverIncluded(quote.getDriverIncluded())
            .additionalNotes(quote.getAdditionalNotes())
            .bidStatus(quote.getBidStatus())
            .acceptedDate(quote.getAcceptedDate() != null ? DateTimeUtils.formatDate(quote.getAcceptedDate(), DateTimeUtils.DATE_FORMAT_3) : null)
            .expiryDate(quote.getExpiryDate() != null ? DateTimeUtils.formatDate(quote.getExpiryDate(), DateTimeUtils.DATE_FORMAT_3) : null)
            .submittedDate(quote.getSubmittedDate() != null ? DateTimeUtils.formatDate(quote.getSubmittedDate(), DateTimeUtils.DATE_FORMAT_3) : null)
            .createdDate(quote.getCreatedDate() != null ? DateTimeUtils.formatDate(quote.getCreatedDate(), DateTimeUtils.DATE_FORMAT_3) : null)
            .supplierEquipmentId(leadItemMapping != null && leadItemMapping.getSupplierEquipment() != null ? leadItemMapping.getSupplierEquipment().getEquipmentId() : null)
            .leadItemDetailsResponseDTO(quote.getLeadItem() != null ? LeadDataMapper.mapLeadItemDetailsToResponseDTO(quote.getLeadItem()) : null)
            .build();
    }

    /**
     * Best-effort admin email — quote submission must not fail if SMTP is down.
     */
    private void notifyAdminOfQuote(SupplierQuoteItem quote, LeadItem leadItem, Supplier supplier) {
        try {
            String adminTo = emailService.getAdminEmail();
            if (adminTo == null || adminTo.isBlank() || "change-me".equalsIgnoreCase(adminTo.trim())) {
                log.warn("Skipping admin quote email: app.mail.adminMail is not configured");
                return;
            }

            Lead lead = leadItem.getLead();
            User supplierUser = supplier.getUser();
            Address jobsite = lead != null ? lead.getJobsiteAddress() : null;

            String productName = leadItem.getProduct() != null && leadItem.getProduct().getName() != null
                ? leadItem.getProduct().getName()
                : AppConstant.DEFAULT_PRODUCT_NAME;
            String jobsiteLocation = "—";
            if (jobsite != null) {
                String city = jobsite.getCity() != null ? jobsite.getCity() : "";
                String state = jobsite.getState() != null ? jobsite.getState() : "";
                String pin = jobsite.getPincode() != null ? jobsite.getPincode() : "";
                jobsiteLocation = (city + ", " + state + " " + pin).trim().replaceAll("^,\\s*|\\s*,$", "");
                if (jobsiteLocation.isBlank()) {
                    jobsiteLocation = "—";
                }
            }

            Map<String, Object> mailData = new HashMap<>();
            mailData.put("leadNumber", lead != null ? lead.getLeadNumber() : "—");
            mailData.put("leadItemId", leadItem.getLeadItemId());
            mailData.put("productName", productName);
            mailData.put("leadQuantity", leadItem.getQuantity());
            mailData.put("rentalStartDate", leadItem.getRentalStartDate());
            mailData.put("rentalEndDate", leadItem.getRentalEndDate());
            mailData.put("jobsiteLocation", jobsiteLocation);
            mailData.put("leadStatus", lead != null && lead.getLeadStatus() != null ? lead.getLeadStatus().name() : "—");

            mailData.put("supplierId", supplier.getSupplierId());
            mailData.put("supplierBusinessName", supplier.getBusinessName() != null ? supplier.getBusinessName() : "—");
            mailData.put("supplierContactName", supplierUser != null && supplierUser.getFullName() != null ? supplierUser.getFullName() : "—");
            mailData.put("supplierPhone", supplierUser != null && supplierUser.getPhoneNumber() != null ? supplierUser.getPhoneNumber() : "—");
            mailData.put("supplierEmail", supplierUser != null && supplierUser.getEmail() != null ? supplierUser.getEmail() : "—");
            mailData.put("supplierGst", supplier.getGstNumber() != null ? supplier.getGstNumber() : "—");
            mailData.put("supplierVerificationStatus",
                supplier.getVerificationStatus() != null ? supplier.getVerificationStatus().name() : "—");

            mailData.put("quoteId", quote.getSupplierQuoteItemId());
            mailData.put("quotedQuantity", quote.getQuantity());
            mailData.put("unitRate", quote.getUnitRate());
            mailData.put("lineSubtotal", quote.getLineSubtotal());
            mailData.put("lineTotal", quote.getLineTotal());
            mailData.put("submittedAt", quote.getSubmittedDate() != null ? quote.getSubmittedDate() : LocalDateTime.now());

            String subject = AppConstant.NEW_SUPPLIER_QUOTE_SUBJECT
                + (lead != null ? lead.getLeadNumber() : leadItem.getLeadItemId())
                + " / "
                + (supplier.getBusinessName() != null ? supplier.getBusinessName() : ("Supplier #" + supplier.getSupplierId()));

            boolean sent = emailService.sendMail(
                adminTo.trim(),
                subject,
                AppConstant.ADMIN_SUPPLIER_QUOTE_TEMPLATE,
                mailData,
                null
            );
            if (!sent) {
                log.warn("Admin quote notification email failed for quoteId={}", quote.getSupplierQuoteItemId());
            }
        } catch (Exception e) {
            log.error("Failed to notify admin of supplier quote {}: {}", quote.getSupplierQuoteItemId(), e.getMessage());
        }
    }
}
