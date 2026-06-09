package com.bidforsure.tools.cartCheckout.models;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BuyerDetailsDto {
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String gstNumber;
    private String jobsiteAddress;
    private String pinCode;
    private String city;
    private String state;
    private String email;
}
