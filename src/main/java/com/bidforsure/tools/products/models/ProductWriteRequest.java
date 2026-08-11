package com.bidforsure.tools.products.models;

import com.bidforsure.tools.products.enums.CapacityUnit;
import lombok.Data;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;
import java.util.Set;

/**
 * Multipart form payload for product create and update.
 * Field names must stay stable for the admin FE FormData contract.
 */
@Data
public class ProductWriteRequest {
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

    /**
     * Rental (non-enquiry) products require a capacity band for matching / master auto-link.
     * Enquiry products may omit capacity.
     */
    public Optional<String> validateCapacityBand() {
        if (enquiry) {
            return Optional.empty();
        }
        if (minCapacity == null || maxCapacity == null || !StringUtils.hasText(capacityUnit)) {
            return Optional.of("Min capacity, max capacity, and capacity unit are required for rental products");
        }
        if (minCapacity > maxCapacity) {
            return Optional.of("Min capacity cannot be greater than max capacity");
        }
        try {
            CapacityUnit.valueOf(capacityUnit.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return Optional.of("Invalid capacity unit: " + capacityUnit);
        }
        return Optional.empty();
    }

    public CapacityUnit resolveCapacityUnitOrNull() {
        if (!StringUtils.hasText(capacityUnit)) {
            return null;
        }
        return CapacityUnit.valueOf(capacityUnit.trim().toUpperCase());
    }
}
