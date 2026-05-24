package com.bidforsure.tools.lead.dtos;

import com.bidforsure.tools.lead.enums.ItemStatus;
import com.bidforsure.tools.products.enums.CapacityUnit;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LeadItemDetailsResponseDTO {

    // Lead Item Info
    private Long leadItemId;
    private String equipmentType;
    private String preferredBrand;
    private Integer quantity;
    private Integer rentalDays;
    private Double estimatedUnitRate;
    private Double estimatedTotalRate;
    private String equipmentDescription;
    private String specialRequirements;
    private ItemStatus itemStatus;
    private String createdAgo;
    private String jobStartDate;
    private String jobEndDate;
    // Lead Info
    private Long leadId;
    private String leadNumber;
    private String city;
    private String state;
    private String pincode;
    private String addressLine1;
    // Product Info
    private Long productId;
    private String productName;
    private String productDescription;
    private Double minCapacity;
    private Double maxCapacity;
    private CapacityUnit capacityUnit;
    //Master Info
    private String brand;
    private String model;

}
