package com.bidforsure.tools.cartCheckout.models;

public interface CartItemProjection {
    Long getCartId();
    Long getProductId();
    String getProductName();
    int getPrice();
    int getQuantity();
}
