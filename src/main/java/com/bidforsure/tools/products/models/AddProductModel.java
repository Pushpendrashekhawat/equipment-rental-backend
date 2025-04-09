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
public class AddProductModel {
    private String name;
    private String description;
    private String shortDescription;
    private String additionalDescription;
    private String primaryImageName;
    private List<String> secondaryImageName;
    private List<VariantData> variants;
    private List<Long> categories;
    private List<Long> subcategories;

    @Setter
    @Getter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class VariantData {
        private String name;
        private String description;
        private String shortDescription;
        private String additionalSpecs;
        private String primaryImage;
        private List<String> secondaryImageName;
        private List<PriceList> priceList;
        private int generalPrice;

        @Setter
        @Getter
        @AllArgsConstructor
        @NoArgsConstructor
        public static class PriceList {
            private long cityId;
            private int amountDaily;
            private int amountWeekly;
            private int amountMonthly;
        }
    }

}
