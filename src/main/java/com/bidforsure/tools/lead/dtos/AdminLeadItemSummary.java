package com.bidforsure.tools.lead.dtos;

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
    private String productName;
    private Integer quantity;
    private String itemStatus;
    private Integer matchRound;
    private String currentGeoRing;
    private Boolean brandPreferenceRelaxed;
    private Boolean matchingStopped;
    private String jobStartDate;
    private String jobEndDate;
    private Double rentalCharge;
    private String rentalUnit;
    private String preferredBrand;
    private String preferredModel;
    private String preferredYear;
    private Integer mappingCount;
    private List<AdminLeadMappingSummary> mappings;
}
