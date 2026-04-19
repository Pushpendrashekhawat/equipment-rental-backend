package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.supplier.dtos.SupplierEquipmentImageDTO;

import java.util.List;

public interface SupplierEquipmentImageService {
    SupplierEquipmentImageDTO addImage(long equipmentId, SupplierEquipmentImageDTO imageDTO);
    SupplierEquipmentImageDTO getImage(long imageId);
    List<SupplierEquipmentImageDTO> getEquipmentImages(long equipmentId);
    SupplierEquipmentImageDTO updateImage(long imageId, SupplierEquipmentImageDTO imageDTO);
    void deleteImage(long imageId);
}

