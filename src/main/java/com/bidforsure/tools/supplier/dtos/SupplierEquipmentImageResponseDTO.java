package com.bidforsure.tools.supplier.dtos;

import com.bidforsure.tools.supplier.enums.ImageType;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SupplierEquipmentImageResponseDTO {
    private Long imageId;
    private Long equipmentId;
    private String fileName;
    private String contentType;
    private ImageType imageType;
    private byte[] imageData;
}
