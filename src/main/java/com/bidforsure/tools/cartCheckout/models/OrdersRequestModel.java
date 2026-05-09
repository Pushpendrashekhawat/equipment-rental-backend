package com.bidforsure.tools.cartCheckout.models;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class OrdersRequestModel {

    private String orderId;
    private String duration;
    private String location;
    private String status;
    private double amount;

    private BuyerDetails buyerDetails;
    private PaymentDetails paymentDetails;
    private Images images;
    private List<ProductDetails> productDetails;


    @Getter
    @Setter
    public static class BuyerDetails {
        private String firstName;
        private String lastName;
        private String phoneNumber;
        private String gstNumber;
        private String jobsiteAddress;
        private String pinCode;
        private String city;
        private String state;
        private String email;
        private String pickup;
        private String returnDate;


    }

    @Getter
    @Setter
    public static class PaymentDetails {
        private double rentalCharges;
        private double gst;
        private double total;


    }

    @Getter
    @Setter
    public static class Images {
        private String icon;
    }

    @Getter
    @Setter
    public static class ProductDetails {
        private Long productId;
//        private String productName;
    }


}
