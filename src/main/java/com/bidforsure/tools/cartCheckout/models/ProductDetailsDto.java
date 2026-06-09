package com.bidforsure.tools.cartCheckout.models;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductDetailsDto {
    private Long productId;
    private Long icon;
    private String productName;
    private String categories;
    private String subcategories;
}
