package com.bidforsure.tools.supplier.controllers;

import com.bidforsure.tools.supplier.dtos.SupplierResponseDTO;
import com.bidforsure.tools.supplier.services.SupplierService;
import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.utils.ResponseModel;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@CrossOrigin
@RestController
@RequestMapping("api/v1/supplier")
@AllArgsConstructor
@Slf4j
public class SupplierDashboardController {
    private SupplierService supplierService;
    /**
     * Get Supplier Details
     * GET /api/v1/supplier/current
     */
    @Secured("ROLE_SUPPLIER")
    @GetMapping("/dashboard")
    public ResponseEntity<?> getSupplierDetails(Authentication authentication) {
        try {
            SupplierResponseDTO supplier = supplierService.getSupplierDetails((User) authentication.getPrincipal());
            return ResponseModel.success("Supplier details retrieved", supplier);
        } catch (Exception e) {
            log.error("Supplier fetch details by phoneNumber failed: {}", e.getMessage());
            return ResponseModel.error(e.getMessage());
        }
    }
}
