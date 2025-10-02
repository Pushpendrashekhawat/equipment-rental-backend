package com.bidforsure.tools.payments;

import com.bidforsure.tools.cartCheckout.models.CheckoutDetails;

public interface RazorpayService {
    String createLink(CheckoutDetails savedCheckoutDetails, double amount);
}
