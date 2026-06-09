package com.bidforsure.tools.cartCheckout.models;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class CartItemMailDto {

    private String productName;

    private int quantity;

    private int price;
}
