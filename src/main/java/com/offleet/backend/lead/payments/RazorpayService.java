package com.offleet.backend.lead.payments;

import com.offleet.backend.lead.cart.models.CheckoutDetails;

public interface RazorpayService {
    String createLink(CheckoutDetails savedCheckoutDetails, double amount);
}
