package com.bidforsure.tools.supplier.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SupplierEquipmentDTO {

    private Long equipmentId;

    @NotBlank(message = "Sub-category is required")
    private String subCategory;

    @NotBlank(message = "Equipment type is required")
    private String equipmentType;

    @NotBlank(message = "Brand is required")
    private String brand;

    private Integer manufacturingYear;

    @NotBlank(message = "Model number is required")
    private String modelNumber;

    @NotBlank(message = "Location address is required")
    private String currentLocationAddress;

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be greater than 0")
    private Integer quantity;

    @NotNull(message = "Daily rate is required")
    @Positive(message = "Daily rate must be greater than 0")
    private Double baseDailyRate;

    @NotNull(message = "Availability status is required")
    private Boolean isAvailable;

    private String conditionStatus;

    private String equipmentStatus;

    private String rcDocumentUrl;

    private String insuranceDocumentUrl;
}

