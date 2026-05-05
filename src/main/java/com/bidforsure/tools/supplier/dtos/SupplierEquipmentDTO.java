package com.bidforsure.tools.supplier.dtos;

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

    /** Existing canonical equipment row. */
    private Long masterEquipmentId;

    private Integer manufacturingYear;

    /** Required when creating a new master equipment record. */
    private Long subcategoryId;

    /** Required when creating a new master equipment record. */
    private String brand;

    /** Required when creating a new master equipment record. */
    private String modelNumber;

    /** Required when creating a new master equipment record. */
    private Double capacity;

    /** Required when creating a new master equipment record. */
    private String capacityUnit;

    private String currentLocationAddress;

    @Positive(message = "Quantity must be greater than 0")
    private Integer quantity;

    @Positive(message = "Daily rate must be greater than 0")
    private Double baseDailyRate;

    private Boolean isAvailable;

    private String conditionStatus;

    private String equipmentStatus;

    private String rcDocumentUrl;

    private String insuranceDocumentUrl;
}
