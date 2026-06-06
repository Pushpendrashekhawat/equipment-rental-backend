package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.supplier.dtos.SupplierEquipmentImageRequestDTO;
import com.bidforsure.tools.supplier.dtos.SupplierEquipmentImageResponseDTO;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface SupplierEquipmentImageService {
    void uploadDocuments(long equipmentId, List<MultipartFile> rcDocument, List<MultipartFile> insuranceDocument, List<MultipartFile> others) throws IOException;
    void uploadProductImages(long equipmentId, List<MultipartFile> images) throws IOException;
    List<SupplierEquipmentImageResponseDTO> getEquipmentImagesByTypes(SupplierEquipmentImageRequestDTO requestDTO);
    void deleteImage(long imageId);
}

