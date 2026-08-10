package com.bidforsure.tools.products.models;

import com.bidforsure.tools.products.enums.CapacityUnit;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
    private boolean enquiry;
    private Double minCapacity;
    private Double maxCapacity;
    private CapacityUnit capacityUnit;
}
