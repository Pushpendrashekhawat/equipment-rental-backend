package com.bidforsure.tools.products.models;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class ProductEnquiry {
    private Long productId;
    private String firstName;
    private String phoneNumber;
    private String email;
    private String city;
    private String rentalPeriod;
}
