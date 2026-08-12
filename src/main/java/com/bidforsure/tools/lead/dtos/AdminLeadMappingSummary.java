package com.bidforsure.tools.lead.dtos;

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
public class AdminLeadMappingSummary {
    private Long mappingId;
    private Long supplierEquipmentId;
    private Long supplierId;
    private String supplierBusinessName;
    private Integer matchScore;
    private Integer matchRound;
    private String geoRing;
    private Boolean isMatched;
    private String matchedDate;
    private Boolean opsAssigned;
}
