package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.exceptions.BadRequestException;
import com.bidforsure.tools.lead.enums.BidStatus;
import com.bidforsure.tools.lead.models.LeadItem;
import com.bidforsure.tools.lead.models.SupplierQuoteItem;
import com.bidforsure.tools.lead.repositories.LeadItemRepository;
import com.bidforsure.tools.lead.repositories.SupplierQuoteItemRepository;
import com.bidforsure.tools.lead.service.LeadService;
import com.bidforsure.tools.supplier.dtos.SupplierQuoteRequest;
import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.supplier.repositories.SupplierRepository;
import com.bidforsure.tools.users.models.User;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@AllArgsConstructor
@Service
public class SupplierQuoteServiceImpl implements SupplierQuoteService {
    private final SupplierQuoteItemRepository supplierQuoteItemRepository;
    private final LeadItemRepository leadItemRepository;
    private final SupplierRepository supplierRepository;
    private final LeadService leadService;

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
        supplierQuoteItemRepository.save(quote);
        leadService.onSupplierQuoteSubmitted(leadItem.getLeadItemId());
    }
}
