package com.bidforsure.tools.lead.dtos;

import com.bidforsure.tools.lead.enums.ItemStatus;
import com.bidforsure.tools.lead.enums.TenureUnit;
import com.bidforsure.tools.products.enums.CapacityUnit;
import com.bidforsure.tools.supplier.dtos.SupplierQuoteResponse;
import com.bidforsure.tools.supplier.enums.RentalUnit;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LeadItemDetailsResponseDTO {

    // Lead Item Info
    private Long leadItemId;
    private Integer quantity;
    private Integer rentalDays;
    private Double estimatedUnitRate;
    private Double estimatedTotalRate;
    private ItemStatus itemStatus;
    private String createdAgo;
    private String jobStartDate;
    private String jobEndDate;
    private String projectName;
    private String projectType;
    private String shiftType;
    private String contractType;
    private Boolean foodIncluded;
    private Boolean accommodationIncluded;
    private Boolean operatorIncluded;
    private Boolean fuelIncluded;
    private Integer advanceRentMonths;
    private Integer paymentTermDays;
    private Boolean isAdvanceIncluded;
    private Double shiftHrs;
    private String rentalUnit;
    private Double rentalUnitRate;
    private String preferredBrand;
    private String preferredModel;
    private String preferredYear;
    /** Set when demand is an exact capacity (null = Product band). */
    private Double exactCapacity;
    private CapacityUnit exactCapacityUnit;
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
    private List<String> categories;
    private List<String> subCategories;
    //Master Info
    private String brand;
    private String model;
    private Integer tenureValue;
    private TenureUnit tenureUnit;
    private Long supplierEquipmentId;
    private Boolean isSupplierEquipmentImageAvailable;
    private List<SupplierQuoteResponse> supplierQuoteResponse;

}
