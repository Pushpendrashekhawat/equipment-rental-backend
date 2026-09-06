package com.bidforsure.tools.supplier.controllers;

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
@RequestMapping("api/v1/supplier/leads")
@AllArgsConstructor
@Slf4j
public class SupplierLeadsController {

    private SupplierService supplierService;

    @PutMapping("/read/{leadItemId}")
    @Secured("ROLE_SUPPLIER")
    public ResponseEntity<?> markLeadAsRead(Authentication authentication, @PathVariable Long leadItemId) {
        return ResponseModel.success("Lead Viewed Successfully", supplierService.markLeadAsRead((User) authentication.getPrincipal(), leadItemId));
    }
}
