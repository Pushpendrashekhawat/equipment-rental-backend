package com.bidforsure.tools.supplier.controllers;

import com.bidforsure.tools.supplier.dtos.*;
import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.supplier.services.SupplierService;
import com.bidforsure.tools.utils.ResponseModel;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("api/v1/supplier")
@Validated
@AllArgsConstructor
@Slf4j
public class SupplierOnboardingController {

    private final SupplierService supplierService;

    /**
     * STEP 1: Mobile Registration
     * POST /api/v1/supplier/register/mobile
     * Request: { "phoneNumber": "9876543210" }
     */
    @PostMapping("/register/mobile")
    public ResponseEntity<?> registerWithMobile(@RequestParam String phoneNumber) {
        log.info("Mobile registration request for: {}", phoneNumber);
        try {
            SupplierResponseDTO supplier = supplierService.initiateMobileRegistration(phoneNumber);
            return ResponseModel.success(
                "Mobile registered successfully. Please Continue on journey.",
                supplier
            );
        } catch (Exception e) {
            log.error("Mobile registration failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * STEP 2: GST Verification
     * POST /api/v1/supplier/1/register/gst
     * Request: { "gstNumber": "29ABCTE1234F1Z2" }
     */
    @PostMapping("/{supplierId}/register/gst")
    public ResponseEntity<?> verifyGST(
        @PathVariable long supplierId,
        @RequestParam @Pattern(
            regexp = "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][A-Z0-9]Z[A-Z0-9]$",
            message = "Invalid GST number"
        ) String gstNumber) {
        log.info("GST verification request for supplier: {}", supplierId);
        try {
            SupplierResponseDTO supplier = supplierService.verifyAndSaveGST(supplierId, gstNumber);
            return ResponseModel.success(
                "GST verified successfully. Proceed to business details.",
                supplier
            );
        } catch (Exception e) {
            log.error("GST verification failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * STEP 3: Business Details & Registered Address
     * POST /api/v1/supplier/1/register/business
     * Full registration request with business details and address
     */
    @PostMapping("/{supplierId}/register/business")
    public ResponseEntity<?> saveBusinessDetails(
        @PathVariable long supplierId,
        @Valid @RequestBody SupplierRegistrationRequestDTO requestDTO) {
        log.info("Business details registration for supplier: {}", supplierId);
        try {
            // Validate phone and GST are already registered
            SupplierResponseDTO supplier = supplierService.saveBusinessDetails(supplierId, requestDTO);
            return ResponseModel.success(
                "Business details saved successfully. Select equipment categories next.",
                supplier
            );
        } catch (Exception e) {
            log.error("Business details save failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * STEP 4: Select Equipment Categories
     * POST /api/v1/supplier/1/register/categories
     * Request: { "subcategoryIds": [1, 2, 3] }
     */
    @PostMapping("/{supplierId}/register/categories")
    public ResponseEntity<?> selectEquipmentCategories(
        @PathVariable long supplierId,
        @RequestBody List<Long> subcategoryIds) {
        log.info("Equipment categories selection for supplier: {}", supplierId);
        try {
            SupplierResponseDTO supplier = supplierService.selectEquipmentCategories(supplierId, subcategoryIds);
            return ResponseModel.success(
                "Equipment categories selected. Proceed to dashboard to add equipment and bank details.",
                supplier
            );
        } catch (Exception e) {
            log.error("Category selection failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * STEP 5: Add Bank Details
     * POST /api/v1/supplier/1/register/bank-details
     */
    @PostMapping("/{supplierId}/register/bank-details")
    public ResponseEntity<?> saveBankDetails(
        @PathVariable long supplierId,
        @Valid @RequestBody SupplierBankDetailsDTO bankDetailsDTO) {
        log.info("Bank details registration for supplier: {}", supplierId);
        try {
            SupplierResponseDTO supplier = supplierService.saveBankDetails(supplierId, bankDetailsDTO);
            return ResponseModel.success(
                "Bank details saved successfully.",
                supplier
            );
        } catch (Exception e) {
            log.error("Bank details save failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * STEP 6: Add Equipment
     * POST /api/v1/supplier/1/register/equipment
     */
    @PostMapping("/{supplierId}/register/equipment")
    public ResponseEntity<?> addEquipment(
        @PathVariable long supplierId,
        @Valid @RequestBody SupplierEquipmentDTO equipmentDTO) {
        log.info("Equipment registration for supplier: {}", supplierId);
        try {
            SupplierResponseDTO supplier = supplierService.addEquipment(supplierId, equipmentDTO);
            return ResponseModel.success(
                "Equipment added successfully. Onboarding completed!",
                supplier
            );
        } catch (Exception e) {
            log.error("Equipment registration failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Get Onboarding Progress
     * GET /api/v1/supplier/1/progress
     */
    @GetMapping("/{supplierId}/progress")
    public ResponseEntity<?> getOnboardingProgress(@PathVariable long supplierId) {
        log.info("Fetching onboarding progress for supplier: {}", supplierId);
        try {
            SupplierOnboardingStepDTO progress = supplierService.getOnboardingProgress(supplierId);
            return ResponseModel.success("Onboarding progress retrieved", progress);
        } catch (Exception e) {
            log.error("Progress fetch failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Get Supplier Details
     * GET /api/v1/supplier/1
     */
    @GetMapping("/{supplierId}")
    public ResponseEntity<?> getSupplierDetails(@PathVariable long supplierId) {
        log.info("Fetching supplier details: {}", supplierId);
        try {
            SupplierResponseDTO supplier = supplierService.getSupplierById(supplierId);
            return ResponseModel.success("Supplier details retrieved", supplier);
        } catch (Exception e) {
            log.error("Supplier fetch failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Get All Suppliers
     * GET /api/v1/supplier/all
     */
    @GetMapping("/all")
    public ResponseEntity<?> getAllSuppliers() {
        log.info("Fetching all suppliers");
        try {
            List<SupplierResponseDTO> suppliers = supplierService.getAllSuppliers();
            return ResponseModel.success("All suppliers retrieved", suppliers);
        } catch (Exception e) {
            log.error("All suppliers fetch failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Update Supplier
     * PUT /api/v1/supplier/1
     */
    @PutMapping("/{supplierId}")
    public ResponseEntity<?> updateSupplier(
        @PathVariable long supplierId,
        @Valid @RequestBody SupplierRegistrationRequestDTO requestDTO) {
        log.info("Updating supplier: {}", supplierId);
        try {
            SupplierResponseDTO supplier = supplierService.updateSupplier(supplierId, requestDTO);
            return ResponseModel.success("Supplier updated successfully", supplier);
        } catch (Exception e) {
            log.error("Supplier update failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Delete Supplier (Soft Delete)
     * DELETE /api/v1/supplier/1
     */
    @DeleteMapping("/{supplierId}")
    public ResponseEntity<?> deleteSupplier(@PathVariable long supplierId) {
        log.info("Deleting supplier: {}", supplierId);
        try {
            supplierService.deleteSupplier(supplierId);
            return ResponseModel.success("Supplier deleted successfully");
        } catch (Exception e) {
            log.error("Supplier deletion failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Verify Supplier (Admin)
     * PUT /api/v1/supplier/1/verify
     */
    @PutMapping("/{supplierId}/verify")
    public ResponseEntity<?> verifySupplier(@PathVariable long supplierId) {
        log.info("Verifying supplier: {}", supplierId);
        try {
            Supplier supplier = supplierService.verifySupplier(supplierId);
            return ResponseModel.success("Supplier verified successfully", supplier);
        } catch (Exception e) {
            log.error("Supplier verification failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Reject Supplier (Admin)
     * PUT /api/v1/supplier/1/reject
     */
    @PutMapping("/{supplierId}/reject")
    public ResponseEntity<?> rejectSupplier(
        @PathVariable long supplierId,
        @RequestParam(required = false) String notes) {
        log.info("Rejecting supplier: {}", supplierId);
        try {
            Supplier supplier = supplierService.rejectSupplier(supplierId, notes != null ? notes : "");
            return ResponseModel.success("Supplier rejected successfully", supplier);
        } catch (Exception e) {
            log.error("Supplier rejection failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Get Supplier Details
     * GET /api/v1/supplier/mobile
     */
    @GetMapping("/mobile/get")
    public ResponseEntity<?> getSupplierDetailsByMobile(@RequestParam String mobile) {
        log.info("Fetching supplier details by phoneNumber: {}", mobile);
        try {
            SupplierResponseDTO supplier = supplierService.getSupplierByPhoneNumber(mobile);
            return ResponseModel.success("Supplier details retrieved", supplier);
        } catch (Exception e) {
            log.error("Supplier fetch details by phoneNumber failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }
}

