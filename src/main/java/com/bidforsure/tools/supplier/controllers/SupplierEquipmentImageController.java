package com.bidforsure.tools.supplier.controllers;


import com.bidforsure.tools.supplier.dtos.SupplierEquipmentImageDTO;
import com.bidforsure.tools.supplier.services.SupplierEquipmentImageService;
import com.bidforsure.tools.utils.ResponseModel;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("api/v1/supplier-equipment-images")
@AllArgsConstructor
@Slf4j
public class SupplierEquipmentImageController {

    private final SupplierEquipmentImageService supplierEquipmentImageService;

    /**
     * Add Image
     * POST /api/v1/supplier-equipment-images
     */
    @PostMapping
    public ResponseEntity<?> addImage(
        @RequestParam long equipmentId,
        @Valid @RequestBody SupplierEquipmentImageDTO imageDTO) {
        log.info("Adding image for equipment: {}", equipmentId);
        try {
            SupplierEquipmentImageDTO savedImage = supplierEquipmentImageService.addImage(equipmentId, imageDTO);
            return ResponseModel.success("Image added successfully", savedImage);
        } catch (Exception e) {
            log.error("Image add failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Get Image Details
     * GET /api/v1/supplier-equipment-images/1
     */
    @GetMapping("/{imageId}")
    public ResponseEntity<?> getImage(@PathVariable long imageId) {
        log.info("Fetching image: {}", imageId);
        try {
            SupplierEquipmentImageDTO image = supplierEquipmentImageService.getImage(imageId);
            return ResponseModel.success("Image retrieved", image);
        } catch (Exception e) {
            log.error("Image fetch failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Get All Images for Equipment
     * GET /api/v1/supplier-equipment-images/equipment/1
     */
    @GetMapping("/equipment/{equipmentId}")
    public ResponseEntity<?> getEquipmentImages(@PathVariable long equipmentId) {
        log.info("Fetching images for equipment: {}", equipmentId);
        try {
            List<SupplierEquipmentImageDTO> images = supplierEquipmentImageService.getEquipmentImages(equipmentId);
            return ResponseModel.success("Equipment images retrieved", images);
        } catch (Exception e) {
            log.error("Equipment images fetch failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Update Image
     * PUT /api/v1/supplier-equipment-images/1
     */
    @PutMapping("/{imageId}")
    public ResponseEntity<?> updateImage(
        @PathVariable long imageId,
        @Valid @RequestBody SupplierEquipmentImageDTO imageDTO) {
        log.info("Updating image: {}", imageId);
        try {
            SupplierEquipmentImageDTO updatedImage = supplierEquipmentImageService.updateImage(imageId, imageDTO);
            return ResponseModel.success("Image updated successfully", updatedImage);
        } catch (Exception e) {
            log.error("Image update failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Delete Image (Soft Delete)
     * DELETE /api/v1/supplier-equipment-images/1
     */
    @DeleteMapping("/{imageId}")
    public ResponseEntity<?> deleteImage(@PathVariable long imageId) {
        log.info("Deleting image: {}", imageId);
        try {
            supplierEquipmentImageService.deleteImage(imageId);
            return ResponseModel.success("Image deleted successfully");
        } catch (Exception e) {
            log.error("Image deletion failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }
}

