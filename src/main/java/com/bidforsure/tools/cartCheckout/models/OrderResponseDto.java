package com.bidforsure.tools.cartCheckout.models;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class OrderResponseDto {

    private String orderId;
    private String duration;
    private String location;
    private String status;
    private double amount;
    private String orderDate;

    private BuyerDetailsDto buyerDetails;
    private PaymentDetailsDto paymentDetails;
    private List<ProductDetailsDto> productDetails;

}
