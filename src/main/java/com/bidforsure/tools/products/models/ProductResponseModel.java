package com.bidforsure.tools.products.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ProductResponseModel {

    private long id;
    private String name;
    private String description;
    private String shortDescription;
    private String categoryId;
    private String subcategoryId;
        private Integer priceStartFrom;
//    private List<Integer> prices;
    private boolean enquiry;
}
