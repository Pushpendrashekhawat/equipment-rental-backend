package com.bidforsure.tools.supplier.controllers;

import com.bidforsure.tools.utils.ResponseModel;
import com.bidforsure.tools.supplier.dtos.SupplierBankDetailsDTO;
import com.bidforsure.tools.supplier.services.SupplierBankDetailsService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin
@RestController
@RequestMapping("api/v1/supplier-bank-details")
@AllArgsConstructor
@Slf4j
public class SupplierBankDetailsController {
    private final SupplierBankDetailsService supplierBankDetailsService;

    /**
     * Add Bank Details
     * POST /api/v1/supplier-bank-details
     */
    @PostMapping
    public ResponseEntity<?> saveBankDetails(
        @RequestParam long supplierId,
        @Valid @RequestBody SupplierBankDetailsDTO bankDetailsDTO) {
        log.info("Saving bank details for supplier: {}", supplierId);
        try {
            SupplierBankDetailsDTO savedDetails = supplierBankDetailsService.saveBankDetails(supplierId, bankDetailsDTO);
            return ResponseModel.success("Bank details saved successfully", savedDetails);
        } catch (Exception e) {
            log.error("Bank details save failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Get Bank Details
     * GET /api/v1/supplier-bank-details/1
     */
    @GetMapping("/{supplierId}")
    public ResponseEntity<?> getBankDetails(@PathVariable long supplierId) {
        log.info("Fetching bank details for supplier: {}", supplierId);
        try {
            SupplierBankDetailsDTO bankDetails = supplierBankDetailsService.getBankDetails(supplierId);
            return ResponseModel.success("Bank details retrieved", bankDetails);
        } catch (Exception e) {
            log.error("Bank details fetch failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Update Bank Details
     * PUT /api/v1/supplier-bank-details/1
     */
    @PutMapping("/{bankDetailId}")
    public ResponseEntity<?> updateBankDetails(
        @PathVariable long bankDetailId,
        @Valid @RequestBody SupplierBankDetailsDTO bankDetailsDTO) {
        log.info("Updating bank details: {}", bankDetailId);
        try {
            SupplierBankDetailsDTO updatedDetails = supplierBankDetailsService.updateBankDetails(bankDetailId, bankDetailsDTO);
            return ResponseModel.success("Bank details updated successfully", updatedDetails);
        } catch (Exception e) {
            log.error("Bank details update failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Delete Bank Details
     * DELETE /api/v1/supplier-bank-details/1
     */
    @DeleteMapping("/{bankDetailId}")
    public ResponseEntity<?> deleteBankDetails(@PathVariable long bankDetailId) {
        log.info("Deleting bank details: {}", bankDetailId);
        try {
            supplierBankDetailsService.deleteBankDetails(bankDetailId);
            return ResponseModel.success("Bank details deleted successfully");
        } catch (Exception e) {
            log.error("Bank details deletion failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }
}

