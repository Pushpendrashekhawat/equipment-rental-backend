package com.bidforsure.tools.cartCheckout.models;

public interface OrderProjection {
    Long getCheckoutId();
    String getOrderId();
    String getDuration();
    String getCity();
    String getState();
    String getCheckoutStatus();
    Double getTotalAmountPay();
    String getCreatedDate();

    String getFirstName();
    String getLastName();
    String getPhoneNumber();
    String getGst();
    String getJobsiteAddress();
    String getPinCode();
    String getEmail();

    Double getRentalCharge();
    Double getTotalGst();

    Long getProductId();
    String getProductName();
}
