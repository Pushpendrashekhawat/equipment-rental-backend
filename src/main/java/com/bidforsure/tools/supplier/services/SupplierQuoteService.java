package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.supplier.dtos.AdminQuoteDecisionRequest;
import com.bidforsure.tools.supplier.dtos.SupplierQuoteRequest;
import com.bidforsure.tools.supplier.dtos.SupplierQuoteResponse;
import com.bidforsure.tools.users.models.User;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SupplierQuoteService {
    void submitQuote(User user, @Valid SupplierQuoteRequest request);

    Page<SupplierQuoteResponse> getSupplierQuotes(User principal, Pageable pageable);

    /** Admin: accept a winning quote; rejects sibling SUBMITTED/DRAFT rows on the same item. */
    SupplierQuoteResponse acceptQuote(Long quoteId, AdminQuoteDecisionRequest request);

    /** Admin: reject a quote. */
    SupplierQuoteResponse rejectQuote(Long quoteId, AdminQuoteDecisionRequest request);
}
