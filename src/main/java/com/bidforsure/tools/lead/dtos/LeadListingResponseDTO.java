package com.bidforsure.tools.lead.dtos;

import com.bidforsure.tools.lead.enums.TenureUnit;
import com.bidforsure.tools.products.enums.CapacityUnit;
import com.bidforsure.tools.supplier.dtos.SupplierQuoteResponse;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LeadListingResponseDTO {

    private Long leadItemId;
    private String productName;
    private String model;
    private String brand;
    private String jobStartDate;
    private String jobEndDate;
    private Double minCapacity;
    private Double maxCapacity;
    private String city;
    private String state;
    private CapacityUnit capacityUnit;
    private String createdAgo;
    private Integer tenureValue;
    private TenureUnit tenureUnit;
    private Boolean viewed;
    private List<SupplierQuoteResponse> supplierQuoteResponse;
}
