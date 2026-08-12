package com.bidforsure.tools.supplier.controllers;

import com.bidforsure.tools.supplier.dtos.SupplierQuoteRequest;
import com.bidforsure.tools.supplier.services.SupplierQuoteService;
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
@RequestMapping("api/v1/supplier-quotation")
@AllArgsConstructor
@Slf4j
public class SupplierQuotationController {

    private final SupplierQuoteService supplierQuoteService;

    @Secured("ROLE_SUPPLIER")
    @PostMapping
    public ResponseEntity<?> submitQuote(Authentication authentication, @Valid @RequestBody SupplierQuoteRequest request) {
        supplierQuoteService.submitQuote((User) authentication.getPrincipal(), request);
        return ResponseModel.success("Quote submitted successfully");
    }
}
