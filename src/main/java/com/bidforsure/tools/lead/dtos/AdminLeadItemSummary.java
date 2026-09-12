package com.bidforsure.tools.lead.dtos;

import com.bidforsure.tools.supplier.dtos.SupplierQuoteResponse;
import com.fasterxml.jackson.annotation.JsonInclude;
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
public class AdminLeadItemSummary {
    private Long leadItemId;
    private Long productId;
    private String productName;
    private Long categoryId;
    private String categoryName;
    private Long subcategoryId;
    private String subcategoryName;
    private Double minCapacity;
    private Double maxCapacity;
    private String capacityUnit;
    private Double exactCapacity;
    private String exactCapacityUnit;
    private Integer quantity;
    private Integer tenureValue;
    private String tenureUnit;
    private String itemStatus;
    private Integer matchRound;
    private String currentGeoRing;
    private Boolean brandPreferenceRelaxed;
    private Boolean matchingStopped;
    private String matchingStopReason;
    private String jobStartDate;
    private String jobEndDate;
    private Double rentalCharge;
    private String rentalUnit;
    private String preferredBrand;
    private String preferredModel;
    private String preferredYear;
    private Integer mappingCount;
    private List<AdminLeadMappingSummary> mappings;
    /** Populated on admin detail (includeMappings); newest first. */
    private List<SupplierQuoteResponse> quotes;
}
