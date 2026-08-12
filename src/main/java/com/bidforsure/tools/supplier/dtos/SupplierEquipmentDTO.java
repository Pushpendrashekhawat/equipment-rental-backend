package com.bidforsure.tools.supplier.dtos;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SupplierEquipmentDTO {
    private Long equipmentId;
    private Long masterEquipmentId;

    @NotNull(message = "Manufacturing year is required")
    @Min(value = 1950, message = "Manufacturing year is invalid")
    @Max(value = 2100, message = "Manufacturing year is invalid")
    private Integer manufacturingYear;

    @NotNull(message = "Subcategory id is required")
    @Positive(message = "Subcategory id must be greater than 0")
    private Long subcategoryId;
    private String brand;
    private String modelNumber;
    private Double capacity;
    private String capacityUnit;
    private String attachments;

    @NotBlank(message = "Address line 1 is required")
    @Size(max = 255, message = "Address line 1 cannot exceed 255 characters")
    private String addressLine1;
    private String district;
    private String state;
    private String pincode;
    private String city;
    @Positive(message = "Quantity must be greater than 0")
    private Integer quantity;
    @Positive(message = "Daily rate must be greater than 0")
    private Double baseDailyRate;
    private Boolean isAvailable;
    private String conditionStatus;
    private String equipmentStatus;
    private Boolean isVerified;
    /** Admin note when equipment was rejected / needs correction. Cleared on verify. */
    private String verificationNotes;
    private Boolean isEquipmentDocumentsAdded;
    private Boolean isEquipmentImagesAdded;
    /** Admin detail: image metadata only (no binary). Fetch bytes via admin image endpoint. */
    private List<SupplierEquipmentImageMetaDTO> images;
}
