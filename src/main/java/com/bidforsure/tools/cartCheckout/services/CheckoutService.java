package com.bidforsure.tools.cartCheckout.services;

import com.bidforsure.tools.cartCheckout.models.CheckoutDetails;
import com.bidforsure.tools.cartCheckout.models.OrdersRequestModel;
import com.bidforsure.tools.products.models.ProductEnquiry;
import org.springframework.data.domain.Page;

import java.security.Principal;

public interface CheckoutService {
    CheckoutDetails saveCheckout(CheckoutDetails details);
    void updateCheckout(CheckoutDetails details);
    void deleteCheckout(long checkoutId);
    CheckoutDetails getById(long checkoutId);
    CheckoutDetails saveEnquiry(Principal principal, ProductEnquiry enquiry);
    Page<OrdersRequestModel> getOrdersDetailsByUserId(Long userId, int start , int size);
    Page<CheckoutDetails> getAllCheckouts(int start, int size);
}
