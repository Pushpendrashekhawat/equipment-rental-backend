package com.bidforsure.tools.supplier.controllers;


import com.bidforsure.tools.supplier.dtos.SupplierEquipmentDTO;
import com.bidforsure.tools.supplier.services.SupplierEquipmentService;
import com.bidforsure.tools.utils.ResponseModel;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("api/v1/supplier-equipment")
@AllArgsConstructor
@Slf4j
public class SupplierEquipmentController {

    private final SupplierEquipmentService supplierEquipmentService;

    /**
     * Add Equipment
     * POST /api/v1/supplier-equipment
     */
    @PostMapping
    public ResponseEntity<?> addEquipment(
        @RequestParam long supplierId,
        @Valid @RequestBody SupplierEquipmentDTO equipmentDTO) {
        log.info("Adding equipment for supplier: {}", supplierId);
        try {
            SupplierEquipmentDTO savedEquipment = supplierEquipmentService.addEquipment(supplierId, equipmentDTO);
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
    @GetMapping("/{equipmentId}")
    public ResponseEntity<?> getEquipment(@PathVariable long equipmentId) {
        log.info("Fetching equipment: {}", equipmentId);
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
     * GET /api/v1/supplier-equipment/supplier/1
     */
    @GetMapping("/supplier/{supplierId}")
    public ResponseEntity<?> getSupplierEquipments(@PathVariable long supplierId) {
        log.info("Fetching all equipment for supplier: {}", supplierId);
        try {
            List<SupplierEquipmentDTO> equipments = supplierEquipmentService.getSupplierEquipments(supplierId);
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
}

