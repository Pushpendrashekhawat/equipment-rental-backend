package com.bidforsure.tools.cartCheckout.services;

import com.bidforsure.tools.cartCheckout.models.CheckoutDetails;
import org.springframework.data.domain.Page;

public interface CheckoutService {
    CheckoutDetails saveCheckout(CheckoutDetails details);
    void updateCheckout(CheckoutDetails details);
    void deleteCheckout(long checkoutId);
    CheckoutDetails getById(long checkoutId);

    Page<CheckoutDetails> getAllCheckouts(int start, int size);
}
