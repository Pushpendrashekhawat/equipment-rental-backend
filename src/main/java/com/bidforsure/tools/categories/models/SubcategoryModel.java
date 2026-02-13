package com.bidforsure.tools.categories.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class SubcategoryModel {
    private long id;
    private String name;

    @JsonProperty("categoryId")
    private long categoryId;
    @JsonProperty("categoryName")
    private String categoryName;
    
    // Minimum price (amountDaily) for products in this subcategory
    // Only included if subcategory has products with prices
    @JsonProperty("priceStartsFrom")
    private Integer priceStartsFrom;
}
