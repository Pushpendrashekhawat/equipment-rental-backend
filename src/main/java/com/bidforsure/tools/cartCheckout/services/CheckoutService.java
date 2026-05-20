package com.bidforsure.tools.cartCheckout.services;

import com.bidforsure.tools.cartCheckout.models.CheckoutDetails;
import com.bidforsure.tools.cartCheckout.models.OrderResponseDto;
import com.bidforsure.tools.enquiry.models.ProductEnquiryRequest;
import com.bidforsure.tools.enquiry.models.Enquiry;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;

import java.util.List;

public interface CheckoutService {
    CheckoutDetails saveCheckout(CheckoutDetails details);
    void updateCheckout(CheckoutDetails details);
    void deleteCheckout(long checkoutId);
    CheckoutDetails getById(long checkoutId);
    Enquiry saveEnquiry(ProductEnquiryRequest enquiry, Authentication authentication);
    List<OrderResponseDto> getOrdersDetailsByUserId(Long userId);
    Page<CheckoutDetails> getAllCheckouts(int start, int size);
}
