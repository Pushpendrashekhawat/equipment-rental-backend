package com.bidforsure.tools.supplier.controllers;

import com.bidforsure.tools.supplier.dtos.SupplierBankDetailsDTO;
import com.bidforsure.tools.supplier.dtos.SupplierBankDetailsResponseDTO;
import com.bidforsure.tools.supplier.services.SupplierBankDetailsService;
import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.utils.ResponseModel;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@CrossOrigin
@RestController
@RequestMapping("api/v1/supplier/bank-details")
@AllArgsConstructor
@Slf4j
public class SupplierBankDetailsController {
    private final SupplierBankDetailsService supplierBankDetailsService;

    /**
     * Add Bank Details
     * POST api/v1/supplier/bank-details
     */
    @Secured("ROLE_SUPPLIER")
    @PostMapping
    public ResponseEntity<?> saveBankDetails(Authentication authentication, @Valid @RequestBody SupplierBankDetailsDTO bankDetailsDTO) {
        try {
            SupplierBankDetailsResponseDTO savedDetails = supplierBankDetailsService.saveBankDetails((User) authentication.getPrincipal(), bankDetailsDTO);
            return ResponseModel.success("Bank details saved successfully", savedDetails);
        } catch (Exception e) {
            log.error("Bank details save failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Get Bank Details
     * GET api/v1/supplier/bank-details
     */
    @Secured("ROLE_SUPPLIER")
    @GetMapping
    public ResponseEntity<?> getBankDetails(Authentication authentication) {
        try {
            SupplierBankDetailsResponseDTO bankDetails = supplierBankDetailsService.getBankDetails((User) authentication.getPrincipal());
            return ResponseModel.success("Bank details retrieved", bankDetails);
        } catch (Exception e) {
            log.error("Bank details fetch failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Update Bank Details
     * PUT api/v1/supplier/bank-details
     */
    @Secured("ROLE_SUPPLIER")
    @PutMapping
    public ResponseEntity<?> updateBankDetails(Authentication authentication, @Valid @RequestBody SupplierBankDetailsDTO bankDetailsDTO) {
        try {
            SupplierBankDetailsResponseDTO updatedDetails = supplierBankDetailsService.updateBankDetails((User) authentication.getPrincipal(), bankDetailsDTO);
            return ResponseModel.success("Bank details updated successfully", updatedDetails);
        } catch (Exception e) {
            log.error("Bank details update failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }

    /**
     * Delete Bank Details
     * DELETE api/v1/supplier/bank-details/1
     */
    @Secured("ROLE_SUPPLIER")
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

