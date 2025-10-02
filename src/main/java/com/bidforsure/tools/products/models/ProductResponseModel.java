package com.bidforsure.tools.products.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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

    @JsonIgnoreProperties({"createdDate","modifiedDate","createdBy","modifiedBy"})
    private List<ProductPrice> prices;
}
