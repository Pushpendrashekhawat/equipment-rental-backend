package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.constant.AppConstant;
import com.bidforsure.tools.exceptions.BadRequestException;
import com.bidforsure.tools.lead.enums.SupplierQuoteStatus;
import com.bidforsure.tools.lead.enums.ItemStatus;
import com.bidforsure.tools.lead.enums.LeadStatus;
import com.bidforsure.tools.lead.mapper.LeadDataMapper;
import com.bidforsure.tools.lead.models.Lead;
import com.bidforsure.tools.lead.models.LeadItem;
import com.bidforsure.tools.lead.models.LeadItemMapping;
import com.bidforsure.tools.lead.models.SupplierQuoteItem;
import com.bidforsure.tools.lead.repositories.LeadItemMappingRepository;
import com.bidforsure.tools.lead.repositories.LeadItemRepository;
import com.bidforsure.tools.lead.repositories.LeadRepository;
import com.bidforsure.tools.lead.repositories.SupplierQuoteItemRepository;
import com.bidforsure.tools.lead.service.LeadService;
import com.bidforsure.tools.settings.models.Address;
import com.bidforsure.tools.smsGateway.EmailService;
import com.bidforsure.tools.supplier.dtos.AdminQuoteDecisionRequest;
import com.bidforsure.tools.supplier.dtos.SupplierQuoteRequest;
import com.bidforsure.tools.supplier.dtos.SupplierQuoteResponse;
import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.supplier.models.SupplierEquipment;
import com.bidforsure.tools.supplier.repositories.SupplierEquipmentRepository;
import com.bidforsure.tools.supplier.repositories.SupplierRepository;
import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.utils.DateTimeUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
@Slf4j
public class SupplierQuoteServiceImpl implements SupplierQuoteService {
    private final SupplierQuoteItemRepository supplierQuoteItemRepository;
    private final LeadItemRepository leadItemRepository;
    private final LeadRepository leadRepository;
    private final SupplierRepository supplierRepository;
    private final SupplierEquipmentRepository supplierEquipmentRepository;
    private final LeadService leadService;
    private final EmailService emailService;
    private final LeadItemMappingRepository leadItemMappingRepository;
    private final String siteName;

    public SupplierQuoteServiceImpl(
            SupplierQuoteItemRepository supplierQuoteItemRepository,
            LeadItemRepository leadItemRepository,
            LeadRepository leadRepository,
            SupplierRepository supplierRepository,
            SupplierEquipmentRepository supplierEquipmentRepository,
            LeadService leadService,
            EmailService emailService,
            LeadItemMappingRepository leadItemMappingRepository,
            @Value("${app.mail.siteName:offleet.com}") String siteName) {
        this.supplierQuoteItemRepository = supplierQuoteItemRepository;
        this.leadItemRepository = leadItemRepository;
        this.leadRepository = leadRepository;
        this.supplierRepository = supplierRepository;
        this.supplierEquipmentRepository = supplierEquipmentRepository;
        this.leadService = leadService;
        this.emailService = emailService;
        this.leadItemMappingRepository = leadItemMappingRepository;
        this.siteName = siteName;
    }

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
            .quoteStatus(SupplierQuoteStatus.SUBMITTED)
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

    @Override
    @Transactional
    public SupplierQuoteResponse acceptQuote(Long quoteId, AdminQuoteDecisionRequest request) {
        SupplierQuoteItem quote = supplierQuoteItemRepository.findById(quoteId)
            .orElseThrow(() -> new NoSuchElementException("Quote not found: " + quoteId));

        if (quote.getQuoteStatus() == SupplierQuoteStatus.ACCEPTED) {
            return mapToResponse(quote);
        }
        if (quote.getQuoteStatus() != SupplierQuoteStatus.SUBMITTED && quote.getQuoteStatus() != SupplierQuoteStatus.DRAFT) {
            throw new BadRequestException("Only SUBMITTED quotes can be accepted (current: " + quote.getQuoteStatus() + ")");
        }

        LeadItem leadItem = quote.getLeadItem();
        if (leadItem == null) {
            throw new BadRequestException("Quote has no lead item");
        }

        boolean alreadyAccepted = supplierQuoteItemRepository
            .findByLeadItemLeadItemIdAndQuoteStatus(leadItem.getLeadItemId(), SupplierQuoteStatus.ACCEPTED)
            .stream()
            .anyMatch(existing -> existing.getSupplierQuoteItemId() != quote.getSupplierQuoteItemId());
        if (alreadyAccepted) {
            throw new BadRequestException("Another quote is already accepted for this lead item");
        }

        SupplierEquipment acceptedEquipment = resolveAcceptedEquipment(quote, request);
        LocalDateTime now = LocalDateTime.now();

        quote.setQuoteStatus(SupplierQuoteStatus.ACCEPTED);
        quote.setAcceptedDate(now);
        supplierQuoteItemRepository.save(quote);

        List<SupplierQuoteItem> siblings = supplierQuoteItemRepository
            .findByLeadItemLeadItemIdOrderBySubmittedDateDesc(leadItem.getLeadItemId());
        for (SupplierQuoteItem sibling : siblings) {
            if (sibling.getSupplierQuoteItemId() == quote.getSupplierQuoteItemId()) {
                continue;
            }
            if (sibling.getQuoteStatus() == SupplierQuoteStatus.SUBMITTED
                || sibling.getQuoteStatus() == SupplierQuoteStatus.DRAFT) {
                sibling.setQuoteStatus(SupplierQuoteStatus.REJECTED);
                supplierQuoteItemRepository.save(sibling);
            }
        }

        leadItem.setItemStatus(ItemStatus.ACCEPTED);
        if (acceptedEquipment != null) {
            leadItem.setAcceptedEquipment(acceptedEquipment);
        }
        leadItemRepository.save(leadItem);
        leadService.onSupplierQuoteAccepted(leadItem.getLeadItemId());

        Lead lead = leadItem.getLead();
        if (lead != null && (lead.getLeadStatus() == LeadStatus.QUALIFIED || lead.getLeadStatus() == LeadStatus.NEW)) {
            lead.setLeadStatus(LeadStatus.UNDER_NEGOTIATION);
            leadRepository.save(lead);
        }

        log.info("Admin accepted quote {} for leadItem {}", quoteId, leadItem.getLeadItemId());
        return mapToResponse(quote);
    }

    @Override
    @Transactional
    public SupplierQuoteResponse rejectQuote(Long quoteId, AdminQuoteDecisionRequest request) {
        SupplierQuoteItem quote = supplierQuoteItemRepository.findById(quoteId)
            .orElseThrow(() -> new NoSuchElementException("Quote not found: " + quoteId));

        if (quote.getQuoteStatus() == SupplierQuoteStatus.REJECTED) {
            return mapToResponse(quote);
        }
        if (quote.getQuoteStatus() == SupplierQuoteStatus.ACCEPTED) {
            throw new BadRequestException("Cannot reject an already accepted quote");
        }
        if (quote.getQuoteStatus() != SupplierQuoteStatus.SUBMITTED && quote.getQuoteStatus() != SupplierQuoteStatus.DRAFT) {
            throw new BadRequestException("Only SUBMITTED quotes can be rejected (current: " + quote.getQuoteStatus() + ")");
        }

        quote.setQuoteStatus(SupplierQuoteStatus.REJECTED);
        if (request != null && StringUtils.hasText(request.getNotes())) {
            String existing = quote.getAdditionalNotes() != null ? quote.getAdditionalNotes() : "";
            String noteLine = "[Admin reject] " + request.getNotes().trim();
            quote.setAdditionalNotes(existing.isBlank() ? noteLine : existing + "\n" + noteLine);
        }
        supplierQuoteItemRepository.save(quote);
        log.info("Admin rejected quote {}", quoteId);
        return mapToResponse(quote);
    }

    private SupplierEquipment resolveAcceptedEquipment(SupplierQuoteItem quote, AdminQuoteDecisionRequest request) {
        LeadItem leadItem = quote.getLeadItem();
        Supplier supplier = quote.getSupplier();

        if (request != null && request.getSupplierEquipmentId() != null) {
            SupplierEquipment equipment = supplierEquipmentRepository.findById(request.getSupplierEquipmentId())
                .orElseThrow(() -> new BadRequestException("Supplier equipment not found: " + request.getSupplierEquipmentId()));
            if (equipment.getSupplier() == null
                || supplier == null
                || equipment.getSupplier().getSupplierId() != supplier.getSupplierId()) {
                throw new BadRequestException("Equipment does not belong to the quoting supplier");
            }
            return equipment;
        }

        if (leadItem == null || supplier == null) {
            return null;
        }
        return leadItemMappingRepository.findByLeadItemAndSupplierEquipment_Supplier(leadItem, supplier).stream()
            .map(LeadItemMapping::getSupplierEquipment)
            .findFirst()
            .orElse(null);
    }

    private SupplierQuoteResponse mapToResponse(SupplierQuoteItem quote) {
        LeadItem leadItem = quote.getLeadItem();
        Lead lead = leadItem != null ? leadItem.getLead() : null;
        Supplier supplier = quote.getSupplier();
        User supplierUser = supplier != null ? supplier.getUser() : null;

        LeadItemMapping leadItemMapping = null;
        if (leadItem != null && supplier != null) {
            leadItemMapping = leadItemMappingRepository
                .findByLeadItemAndSupplierEquipment_Supplier(leadItem, supplier)
                .stream()
                .findFirst()
                .orElse(null);
        }

        return SupplierQuoteResponse.builder()
            .supplierQuoteItemId(quote.getSupplierQuoteItemId())
            .leadId(lead != null ? lead.getLeadId() : null)
            .leadNumber(lead != null ? lead.getLeadNumber() : null)
            .leadItemId(leadItem != null ? leadItem.getLeadItemId() : null)
            .supplierId(supplier != null ? supplier.getSupplierId() : null)
            .supplierBusinessName(supplier != null ? supplier.getBusinessName() : null)
            .supplierContactName(supplierUser != null ? supplierUser.getFullName() : null)
            .supplierPhone(supplierUser != null ? supplierUser.getPhoneNumber() : null)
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
            .quoteStatus(quote.getQuoteStatus())
            .acceptedDate(quote.getAcceptedDate() != null ? DateTimeUtils.formatDate(quote.getAcceptedDate(), DateTimeUtils.DATE_FORMAT_3) : null)
            .expiryDate(quote.getExpiryDate() != null ? DateTimeUtils.formatDate(quote.getExpiryDate(), DateTimeUtils.DATE_FORMAT_3) : null)
            .submittedDate(quote.getSubmittedDate() != null ? DateTimeUtils.formatDate(quote.getSubmittedDate(), DateTimeUtils.DATE_FORMAT_3) : null)
            .createdDate(quote.getCreatedDate() != null ? DateTimeUtils.formatDate(quote.getCreatedDate(), DateTimeUtils.DATE_FORMAT_3) : null)
            .supplierEquipmentId(leadItemMapping != null && leadItemMapping.getSupplierEquipment() != null
                ? leadItemMapping.getSupplierEquipment().getEquipmentId() : null)
            .leadItemDetailsResponseDTO(leadItem != null ? LeadDataMapper.mapLeadItemDetailsToResponseDTO(leadItem) : null)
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

            Long leadId = lead != null ? lead.getLeadId() : null;
            String reviewUrl = buildAdminLeadDeepLink(leadId);

            Map<String, Object> mailData = new HashMap<>();
            mailData.put("leadNumber", lead != null ? lead.getLeadNumber() : "—");
            mailData.put("leadId", leadId);
            mailData.put("leadItemId", leadItem.getLeadItemId());
            mailData.put("productName", productName);
            mailData.put("leadQuantity", leadItem.getQuantity());
            mailData.put("rentalStartDate", leadItem.getRentalStartDate());
            mailData.put("rentalEndDate", leadItem.getRentalEndDate());
            mailData.put("jobsiteLocation", jobsiteLocation);
            mailData.put("leadStatus", lead != null && lead.getLeadStatus() != null ? lead.getLeadStatus().name() : "—");
            mailData.put("siteName", siteName);
            mailData.put("reviewUrl", reviewUrl);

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

    private String buildAdminLeadDeepLink(Long leadId) {
        if (leadId == null) {
            return "https://" + siteName + "/admin/leads";
        }
        String host = siteName == null || siteName.isBlank() ? "offleet.com" : siteName.trim();
        if (host.startsWith("http://") || host.startsWith("https://")) {
            return host.replaceAll("/$", "") + "/admin/leads/" + leadId;
        }
        return "https://" + host.replaceAll("/$", "") + "/admin/leads/" + leadId;
    }
}
