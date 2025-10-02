package com.bidforsure.tools.cartCheckout.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CheckoutDetailsToProceed {

    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String email;
    private String gstOrPan;
    private String jobSiteAddress;
    private String townCityAddress;
    private String state;
    private String pin;

}
