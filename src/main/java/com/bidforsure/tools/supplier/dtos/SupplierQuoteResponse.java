package com.bidforsure.tools.supplier.dtos;

import com.bidforsure.tools.lead.dtos.LeadItemDetailsResponseDTO;
import com.bidforsure.tools.lead.enums.SupplierQuoteStatus;
import com.bidforsure.tools.lead.enums.PaymentTerms;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Data
@Builder
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SupplierQuoteResponse {

    private Long supplierQuoteItemId;
    private Long leadId;
    private String leadNumber;
    private Long leadItemId;
    private Long supplierId;
    private String supplierBusinessName;
    private String supplierContactName;
    private String supplierPhone;
    private Integer quantity;
    private Double unitRate;
    private Double lineSubtotal;
    private Double gstAmount;
    private Double lineTotal;
    private Double discountOffered;
    private Double discountPercentage;
    private Integer deliveryDays;
    private PaymentTerms paymentTerms;
    private Double advancePercentage;
    private Double advanceAmount;
    private Boolean insuranceIncluded;
    private Boolean maintenanceIncluded;
    private Boolean driverIncluded;
    private String additionalNotes;
    private SupplierQuoteStatus quoteStatus;
    private String acceptedDate;
    private String expiryDate;
    private String submittedDate;
    private String createdDate;
    private Long supplierEquipmentId;
    private LeadItemDetailsResponseDTO leadItemDetailsResponseDTO;
}
