package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.supplier.dtos.SupplierQuoteRequest;
import com.bidforsure.tools.users.models.User;
import jakarta.validation.Valid;

public interface SupplierQuoteService {
    void submitQuote(User user, @Valid SupplierQuoteRequest request);
}
