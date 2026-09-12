package com.bidforsure.tools.supplier.controllers;

import com.bidforsure.tools.supplier.dtos.AdminQuoteDecisionRequest;
import com.bidforsure.tools.supplier.dtos.SupplierQuoteRequest;
import com.bidforsure.tools.supplier.dtos.SupplierQuoteResponse;
import com.bidforsure.tools.supplier.services.SupplierQuoteService;
import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.utils.ResponseModel;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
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

    @Secured("ROLE_SUPPLIER")
    @GetMapping("/quotes")
    public ResponseEntity<Page<SupplierQuoteResponse>> getSupplierQuotes(Authentication authentication, @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(supplierQuoteService.getSupplierQuotes((User) authentication.getPrincipal(), pageable));
    }

    /**
     * Ops: accept a winning quote. Sibling SUBMITTED/DRAFT quotes on the same item are rejected.
     * PUT /api/v1/supplier-quotation/admin/{quoteId}/accept
     */
    @Secured("ROLE_ADMIN")
    @PutMapping("/admin/{quoteId}/accept")
    public ResponseEntity<?> acceptQuote(@PathVariable Long quoteId,
                                         @RequestBody(required = false) AdminQuoteDecisionRequest request) {
        SupplierQuoteResponse quote = supplierQuoteService.acceptQuote(quoteId, request);
        return ResponseModel.success("Quote accepted successfully", quote);
    }

    /**
     * Ops: reject a quote.
     * PUT /api/v1/supplier-quotation/admin/{quoteId}/reject
     */
    @Secured("ROLE_ADMIN")
    @PutMapping("/admin/{quoteId}/reject")
    public ResponseEntity<?> rejectQuote(@PathVariable Long quoteId,
                                         @RequestBody(required = false) AdminQuoteDecisionRequest request) {
        SupplierQuoteResponse quote = supplierQuoteService.rejectQuote(quoteId, request);
        return ResponseModel.success("Quote rejected successfully", quote);
    }
}
