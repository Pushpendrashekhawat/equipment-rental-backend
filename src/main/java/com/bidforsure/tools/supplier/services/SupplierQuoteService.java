package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.supplier.dtos.SupplierQuoteRequest;
import com.bidforsure.tools.supplier.dtos.SupplierQuoteResponse;
import com.bidforsure.tools.users.models.User;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SupplierQuoteService {
    void submitQuote(User user, @Valid SupplierQuoteRequest request);

    Page<SupplierQuoteResponse> getSupplierQuotes(User principal, Pageable pageable);
}
