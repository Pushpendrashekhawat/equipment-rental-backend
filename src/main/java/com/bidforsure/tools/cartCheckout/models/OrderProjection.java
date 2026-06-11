package com.bidforsure.tools.cartCheckout.models;


public interface OrderProjection {
    String getOrderId();
    String getDuration();
    String getCity();
    String getState();
    String getCheckoutStatus();
    Double getTotalAmountPay();
    String getCreatedDate();

    // Buyer
    String getFirstName();
    String getLastName();
    String getPhoneNumber();
    String getGst();
    String getJobsiteAddress();
    String getPinCode();
    String getEmail();

    // Payment
    Double getRentalCharge();
    Double getTotalGst();

    // Product
    Long getProductId();
    String getProductName();
    Long getProductImageId();
    String getCategories();
    String getSubcategories();
}
