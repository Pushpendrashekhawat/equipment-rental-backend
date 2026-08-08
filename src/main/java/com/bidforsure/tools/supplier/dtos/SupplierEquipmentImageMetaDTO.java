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
public class SupplierEquipmentImageMetaDTO {
    private Long imageId;
    private Long equipmentId;
    private String fileName;
    private String contentType;
    private ImageType imageType;
}
