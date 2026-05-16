package com.bidforsure.tools.supplier.dtos;

import com.bidforsure.tools.supplier.enums.ImageType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SupplierEquipmentImageRequestDTO {
    private long equipmentId;
    private List<ImageType> imageTypes;
}

