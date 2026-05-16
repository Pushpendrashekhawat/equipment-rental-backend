package com.bidforsure.tools.supplier.controllers;

import com.bidforsure.tools.products.DTO.ProductModelsResponse;
import com.bidforsure.tools.products.services.ProductModelService;
import com.bidforsure.tools.supplier.dtos.SupplierEquipmentDTO;
import com.bidforsure.tools.supplier.services.SupplierEquipmentService;
import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.utils.ResponseModel;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("api/v1/supplier-equipment")
@AllArgsConstructor
@Slf4j
public class SupplierEquipmentController {
    private final SupplierEquipmentService supplierEquipmentService;
    private final ProductModelService productModelService;
    /**
     * Add Equipment
     * POST /api/v1/supplier-equipment
     */
    @Secured("ROLE_SUPPLIER")
    @PostMapping
    public ResponseEntity<?> addEquipment(Authentication authentication, @Valid @RequestBody SupplierEquipmentDTO equipmentDTO) {
        try {
            SupplierEquipmentDTO savedEquipment = supplierEquipmentService.addEquipment((User) authentication.getPrincipal(), equipmentDTO);
            return ResponseModel.success("Equipment added successfully", savedEquipment);
        } catch (Exception e) {
            log.error("Equipment add failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }
    /**
     * Get Equipment Details
     * GET /api/v1/supplier-equipment/1
     */
    @Secured("ROLE_SUPPLIER")
    @GetMapping("/{equipmentId}")
    public ResponseEntity<?> getEquipment(@PathVariable long equipmentId) {
        try {
            SupplierEquipmentDTO equipment = supplierEquipmentService.getEquipment(equipmentId);
            return ResponseModel.success("Equipment retrieved", equipment);
        } catch (Exception e) {
            log.error("Equipment fetch failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Get All Equipment for Supplier
     * GET /api/v1/supplier-equipment/supplier
     */
    @Secured("ROLE_SUPPLIER")
    @GetMapping("/supplier")
    public ResponseEntity<?> getSupplierEquipments(Authentication authentication) {
        try {
            List<SupplierEquipmentDTO> equipments = supplierEquipmentService.getSupplierEquipments((User) authentication.getPrincipal());
            return ResponseModel.success("Supplier equipment retrieved", equipments);
        } catch (Exception e) {
            log.error("Supplier equipment fetch failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Update Equipment
     * PUT /api/v1/supplier-equipment/1
     */
    @Secured("ROLE_SUPPLIER")
    @PutMapping("/{equipmentId}")
    public ResponseEntity<?> updateEquipment(
        @PathVariable long equipmentId,
        @Valid @RequestBody SupplierEquipmentDTO equipmentDTO) {
        log.info("Updating equipment: {}", equipmentId);
        try {
            SupplierEquipmentDTO updatedEquipment = supplierEquipmentService.updateEquipment(equipmentId, equipmentDTO);
            return ResponseModel.success("Equipment updated successfully", updatedEquipment);
        } catch (Exception e) {
            log.error("Equipment update failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Delete Equipment (Soft Delete)
     * DELETE /api/v1/supplier-equipment/1
     */
    @Secured("ROLE_SUPPLIER")
    @DeleteMapping("/{equipmentId}")
    public ResponseEntity<?> deleteEquipment(@PathVariable long equipmentId) {
        log.info("Deleting equipment: {}", equipmentId);
        try {
            supplierEquipmentService.deleteEquipment(equipmentId);
            return ResponseModel.success("Equipment deleted successfully");
        } catch (Exception e) {
            log.error("Equipment deletion failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Get Equipment Details
     * GET /api/v1/supplier-equipment/brands
     */
    @Secured("ROLE_SUPPLIER")
    @GetMapping("/brands")
    public ResponseEntity<?> getAllBrandNames() {
        try {
            List<String> modelsResponses = productModelService.getAllBrandNames();
            return ResponseModel.success("Brands retrieved", modelsResponses);
        } catch (Exception e) {
            log.error("Brands fetch failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Get Equipment Details
     * GET /api/v1/supplier-equipment/models
     */
    @Secured("ROLE_SUPPLIER")
    @GetMapping("/models")
    public ResponseEntity<?> getModelsByBrandNames(@RequestParam String brandName) {
        try {
            List<ProductModelsResponse> modelsResponses = productModelService.getModelsByBrandNames(brandName);
            return ResponseModel.success("Models retrieved", modelsResponses);
        } catch (Exception e) {
            log.error("Models fetch failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }
}

