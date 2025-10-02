package com.bidforsure.tools.categories.models;

import com.fasterxml.jackson.annotation.JsonIncludeProperties;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class SubcategoryWithPriceModel {
    private long id;
    private String name;
    private String description;
    private String imageName;
    private boolean status;

    @JsonIncludeProperties({"id","name","description","imageName"})
    private Category category;
    private Integer priceStartsFrom; // Minimum daily price from all products in this subcategory


}
