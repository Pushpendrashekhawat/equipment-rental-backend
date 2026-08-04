package com.bidforsure.tools.lead.dtos;

import com.bidforsure.tools.lead.enums.GeoRing;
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
public class MatchActionResponse {
    private Long leadId;
    private Long leadItemId;
    private String leadStatus;
    private int mappedCount;
    private int matchRound;
    private GeoRing geoRing;
    private boolean brandRelaxed;
    private String message;
}
