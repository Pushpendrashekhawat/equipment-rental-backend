package com.bidforsure.tools.products.models;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;

@Data
public class ProductAddRequest {
    private String name;
    private String description;
    private String shortDescription;
    private String additionalDescription;
    private String prices;
    private boolean enquiry;
    private Set<Long> categories;
    private Set<Long> subcategories;
    private MultipartFile primaryImg;
    private MultipartFile[] othersImg;
    private Double minCapacity;
    private Double maxCapacity;
    private String capacityUnit;
}
