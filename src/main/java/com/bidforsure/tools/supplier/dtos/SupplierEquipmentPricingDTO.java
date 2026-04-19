package com.bidforsure.tools.supplier.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SupplierEquipmentPricingDTO {

    @NotNull(message = "Pricing type is required")
    private String pricingType; // HOURLY, DAILY, WEEKLY, MONTHLY

    @NotNull(message = "Rate is required")
    @Positive(message = "Rate must be greater than 0")
    private Double rate;

    @NotNull(message = "Minimum days is required")
    @Positive(message = "Minimum days must be greater than 0")
    private Integer minimumDays;

    private Double discountPercentage = 0.0;

    private Double discountRate;

    private LocalDate validFrom;

    private LocalDate validTill;

    @NotNull(message = "Active status is required")
    private Boolean isActive;
}

