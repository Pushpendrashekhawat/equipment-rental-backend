package com.bidforsure.tools.cartCheckout.services;

import com.bidforsure.tools.cartCheckout.models.CheckoutDetails;
import com.bidforsure.tools.cartCheckout.models.OrderResponseDto;
import com.bidforsure.tools.products.models.ProductEnquiry;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;

import java.security.Principal;

public interface CheckoutService {
    CheckoutDetails saveCheckout(CheckoutDetails details);
    void updateCheckout(CheckoutDetails details);
    void deleteCheckout(long checkoutId);
    CheckoutDetails getById(long checkoutId);
    CheckoutDetails saveEnquiry(ProductEnquiry enquiry,  Authentication authentication);
    Page<OrderResponseDto> getOrdersDetailsByUserId(Long userId, int start , int size);
    Page<CheckoutDetails> getAllCheckouts(int start, int size);
}
