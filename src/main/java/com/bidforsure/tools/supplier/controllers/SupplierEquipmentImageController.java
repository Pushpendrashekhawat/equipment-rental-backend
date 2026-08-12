package com.bidforsure.tools.supplier.controllers;


import com.bidforsure.tools.exceptions.BadRequestException;
import com.bidforsure.tools.supplier.dtos.SupplierEquipmentImageResponseDTO;
import com.bidforsure.tools.supplier.enums.ImageType;
import com.bidforsure.tools.supplier.mapper.SupplierDataMapper;
import com.bidforsure.tools.supplier.services.SupplierEquipmentImageService;
import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.utils.ResponseModel;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.Authentication;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Stream;

@CrossOrigin
@RestController
@RequestMapping("api/v1/supplier/equipment")
@AllArgsConstructor
@Slf4j
public class SupplierEquipmentImageController {
    private final SupplierEquipmentImageService supplierEquipmentImageService;

    @Secured("ROLE_SUPPLIER")
    @PostMapping(value = "/documents", consumes = "multipart/form-data")
    public ResponseEntity<?> uploadDocuments(Authentication authentication, @RequestParam long equipmentId, @RequestParam(value = "rcDocument", required = false) List<MultipartFile> rcDocument,
                                             @RequestParam(value = "insuranceDocument", required = false) List<MultipartFile> insuranceDocument, @RequestParam(value = "otherDocument", required = false) List<MultipartFile> otherDocument, @RequestParam(defaultValue = "false") boolean update) throws BadRequestException {
        if (Stream.of(rcDocument, insuranceDocument, otherDocument).allMatch(CollectionUtils::isEmpty)) {
            throw new BadRequestException("At least one document must be uploaded");
        }
        try {
            if(!update) {
                supplierEquipmentImageService.uploadDocuments((User) authentication.getPrincipal(), equipmentId, rcDocument, insuranceDocument, otherDocument);
            } else {
                supplierEquipmentImageService.updateDocuments((User) authentication.getPrincipal(), equipmentId, rcDocument, insuranceDocument, otherDocument);
            }
            return ResponseModel.success("Documents uploaded successfully");
        } catch (Exception e) {
            log.error("Document upload failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    @Secured("ROLE_SUPPLIER")
    @PostMapping(value = "/product/images", consumes = "multipart/form-data")
    public ResponseEntity<?> uploadProductImages(Authentication authentication, @RequestParam long equipmentId, @RequestParam("images") List<MultipartFile> images) {
        try {
            supplierEquipmentImageService.uploadProductImages((User) authentication.getPrincipal(), equipmentId, images);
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
    public ResponseEntity<?> deleteImage(Authentication authentication, @PathVariable long imageId) {
        try {
            supplierEquipmentImageService.deleteImage((User) authentication.getPrincipal(), imageId);
            return ResponseModel.success("Image deleted successfully");
        } catch (Exception e) {
            log.error("Image deletion failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }
}

