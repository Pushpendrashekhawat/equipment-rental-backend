package com.bidforsure.tools.supplier.controllers;


import com.bidforsure.tools.supplier.dtos.SupplierEquipmentImageRequestDTO;
import com.bidforsure.tools.supplier.dtos.SupplierEquipmentImageResponseDTO;
import com.bidforsure.tools.supplier.enums.ImageType;
import com.bidforsure.tools.supplier.mapper.SupplierDataMapper;
import com.bidforsure.tools.supplier.services.SupplierEquipmentImageService;
import com.bidforsure.tools.utils.ResponseModel;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("api/v1/supplier/equipment")
@AllArgsConstructor
@Slf4j
public class SupplierEquipmentImageController {
    private final SupplierEquipmentImageService supplierEquipmentImageService;

    @Secured("ROLE_SUPPLIER")
    @PostMapping(value = "/documents", consumes = "multipart/form-data")
    public ResponseEntity<?> uploadDocuments(@RequestParam long equipmentId, @RequestParam("rcDocument") List<MultipartFile> rcDocument,
                                             @RequestParam("insuranceDocument") List<MultipartFile> insuranceDocument, @RequestParam("otherDocument") List<MultipartFile> otherDocument) {
        try {
            supplierEquipmentImageService.uploadDocuments(equipmentId, rcDocument, insuranceDocument, otherDocument);
            return ResponseModel.success("RC and insurance documents uploaded successfully");
        } catch (Exception e) {
            log.error("Document upload failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    @Secured("ROLE_SUPPLIER")
    @PostMapping(value = "/product/images", consumes = "multipart/form-data")
    public ResponseEntity<?> uploadProductImages(@RequestParam long equipmentId, @RequestParam("images") List<MultipartFile> images) {
        try {
            supplierEquipmentImageService.uploadProductImages(equipmentId, images);
            return ResponseModel.success("Product images uploaded successfully");
        } catch (Exception e) {
            log.error("Product image upload failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    @Secured("ROLE_SUPPLIER")
    @GetMapping("/types/get")
    public ResponseEntity<?> getEquipmentImagesByTypes(@RequestParam Long equipmentId, @RequestParam List<ImageType> imageTypes) {
        try {
            List<SupplierEquipmentImageResponseDTO> images = supplierEquipmentImageService.getEquipmentImagesByTypes(SupplierDataMapper.mapToEquipmentImageRequestDTO(equipmentId, imageTypes));
            return ResponseModel.success("Images retrieved successfully", images);
        } catch (Exception e) {
            log.error("Failed to fetch images: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    @Secured("ROLE_SUPPLIER")
    @DeleteMapping("/{imageId}")
    public ResponseEntity<?> deleteImage(@PathVariable long imageId) {
        try {
            supplierEquipmentImageService.deleteImage(imageId);
            return ResponseModel.success("Image deleted successfully");
        } catch (Exception e) {
            log.error("Image deletion failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }
}

