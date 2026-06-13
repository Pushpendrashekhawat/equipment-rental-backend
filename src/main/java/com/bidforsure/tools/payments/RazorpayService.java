package com.bidforsure.tools.payments;

import com.bidforsure.tools.cartCheckout.models.CheckoutDetails;
import com.bidforsure.tools.lead.models.Lead;
import com.bidforsure.tools.lead.models.LeadPayment;

public interface RazorpayService {
    String createLink(CheckoutDetails savedCheckoutDetails, double amount);

    String createPaymentLink(Lead lead, LeadPayment leadPayment);
}
