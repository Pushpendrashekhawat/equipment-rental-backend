package com.bidforsure.tools.supplier.controllers;

import com.bidforsure.tools.smsGateway.EmailService;
import com.bidforsure.tools.supplier.models.SupplierQuery;
import com.bidforsure.tools.supplier.services.SupplierQueryServices;
import com.bidforsure.tools.utils.ResponseModel;
import com.bidforsure.tools.utils.SearchRequestModel;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@CrossOrigin
@RestController
@RequestMapping("supplierQuery")
@AllArgsConstructor
public class SupplierController {
    private SupplierQueryServices supplierQueryServices;
    private EmailService emailService;

    @PostMapping("newQuery")
    ResponseEntity<?> newQuery(@RequestBody SupplierQuery supplierQuery) {


        Map<String, Object> mailData = Map.of(
            "supplier", supplierQuery,
            "submittedAt", java.time.LocalDateTime.now()
        );

        boolean mailSent = emailService.sendMail(
            emailService.getSupportEmail(), "🚀 New Supplier Registration - " + supplierQuery.getCompanyName(),
            "suppiler-admin-notification", mailData,
            null);

        if (!mailSent) {
            return ResponseModel.error("Query submitting failed. Please try again.");
        }
        this.supplierQueryServices.newQuery(supplierQuery);

        return ResponseModel.success("Supplier inquiry submitted successfully. Our team will contact you soon.");
    }

    @PostMapping("search")
    ResponseEntity<?> SearchQuery(@RequestBody SearchRequestModel searchRequest) {
        Page<SupplierQuery> supplierQueries = this.supplierQueryServices.searchQuery(searchRequest);
        return ResponseModel.success("Query Submitted Successfully", supplierQueries);
    }

    @DeleteMapping("deleteById/{id}")
    ResponseEntity<?> deleteQuery(@PathVariable long id) {
        this.supplierQueryServices.delete(id);
        return ResponseModel.deleted();
    }
}
