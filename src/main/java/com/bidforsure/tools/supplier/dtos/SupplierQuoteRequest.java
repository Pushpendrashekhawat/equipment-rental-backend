package com.bidforsure.tools.supplier.dtos;

import com.bidforsure.tools.lead.enums.PaymentTerms;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class SupplierQuoteRequest {
    @NotNull
    private Long leadItemId;
    @NotNull
    @Positive
    private Integer quantity = 1;
    @NotNull
    @Positive
    private Double unitRate;
    private Double discountOffered;
    private Double discountPercentage;
    private Integer deliveryDays;
    private PaymentTerms paymentTerms = PaymentTerms.ADVANCE;
    private Double advancePercentage;
    private Double advanceAmount;
    private Boolean insuranceIncluded = false;
    private Boolean maintenanceIncluded = false;
    private Boolean driverIncluded = false;
    private String additionalNotes;
    private LocalDateTime expiryDate;
}
