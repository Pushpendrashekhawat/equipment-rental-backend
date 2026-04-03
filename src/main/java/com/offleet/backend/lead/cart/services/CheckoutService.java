package com.offleet.backend.lead.cart.services;

import com.offleet.backend.lead.cart.models.CheckoutDetails;
import org.springframework.data.domain.Page;

public interface CheckoutService {
    CheckoutDetails saveCheckout(CheckoutDetails details);
    void updateCheckout(CheckoutDetails details);
    void deleteCheckout(long checkoutId);
    CheckoutDetails getById(long checkoutId);

    Page<CheckoutDetails> getAllCheckouts(int start, int size);
}
