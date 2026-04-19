package com.bidforsure.tools.supplier.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SupplierEquipmentImageDTO {

    @NotBlank(message = "Image URL is required")
    private String imageUrl;

    @NotNull(message = "Image type is required")
    private String imageType; // FRONT, SIDE, BACK, OTHER

    private Integer displayOrder = 0;
}

