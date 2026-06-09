package com.bidforsure.tools.cartCheckout.models;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaymentDetailsDto {
    private double rentalCharges;
    private double gst;
    private double total;
}
