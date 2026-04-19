package com.bidforsure.tools.supplier.controllers;

import com.bidforsure.tools.supplier.dtos.SupplierEquipmentPricingDTO;
import com.bidforsure.tools.supplier.services.SupplierEquipmentPricingService;
import com.bidforsure.tools.utils.ResponseModel;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("api/v1/supplier-equipment-pricing")
@AllArgsConstructor
@Slf4j
public class SupplierEquipmentPricingController {

    private final SupplierEquipmentPricingService supplierEquipmentPricingService;

    /**
     * Add Pricing
     * POST /api/v1/supplier-equipment-pricing
     */
    @PostMapping
    public ResponseEntity<?> addPricing(
        @RequestParam long equipmentId,
        @Valid @RequestBody SupplierEquipmentPricingDTO pricingDTO) {
        log.info("Adding pricing for equipment: {}", equipmentId);
        try {
            SupplierEquipmentPricingDTO savedPricing = supplierEquipmentPricingService.addPricing(equipmentId, pricingDTO);
            return ResponseModel.success("Pricing added successfully", savedPricing);
        } catch (Exception e) {
            log.error("Pricing add failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Get Pricing Details
     * GET /api/v1/supplier-equipment-pricing/1
     */
    @GetMapping("/{pricingId}")
    public ResponseEntity<?> getPricing(@PathVariable long pricingId) {
        log.info("Fetching pricing: {}", pricingId);
        try {
            SupplierEquipmentPricingDTO pricing = supplierEquipmentPricingService.getPricing(pricingId);
            return ResponseModel.success("Pricing retrieved", pricing);
        } catch (Exception e) {
            log.error("Pricing fetch failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Get All Pricing for Equipment
     * GET /api/v1/supplier-equipment-pricing/equipment/1
     */
    @GetMapping("/equipment/{equipmentId}")
    public ResponseEntity<?> getEquipmentPricing(@PathVariable long equipmentId) {
        log.info("Fetching pricing for equipment: {}", equipmentId);
        try {
            List<SupplierEquipmentPricingDTO> pricings = supplierEquipmentPricingService.getEquipmentPricing(equipmentId);
            return ResponseModel.success("Equipment pricing retrieved", pricings);
        } catch (Exception e) {
            log.error("Equipment pricing fetch failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Update Pricing
     * PUT /api/v1/supplier-equipment-pricing/1
     */
    @PutMapping("/{pricingId}")
    public ResponseEntity<?> updatePricing(
        @PathVariable long pricingId,
        @Valid @RequestBody SupplierEquipmentPricingDTO pricingDTO) {
        log.info("Updating pricing: {}", pricingId);
        try {
            SupplierEquipmentPricingDTO updatedPricing = supplierEquipmentPricingService.updatePricing(pricingId, pricingDTO);
            return ResponseModel.success("Pricing updated successfully", updatedPricing);
        } catch (Exception e) {
            log.error("Pricing update failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Delete Pricing
     * DELETE /api/v1/supplier-equipment-pricing/1
     */
    @DeleteMapping("/{pricingId}")
    public ResponseEntity<?> deletePricing(@PathVariable long pricingId) {
        log.info("Deleting pricing: {}", pricingId);
        try {
            supplierEquipmentPricingService.deletePricing(pricingId);
            return ResponseModel.success("Pricing deleted successfully");
        } catch (Exception e) {
            log.error("Pricing deletion failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }
}

