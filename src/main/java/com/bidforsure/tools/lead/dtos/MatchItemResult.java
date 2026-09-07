package com.bidforsure.tools.lead.dtos;

import com.bidforsure.tools.lead.enums.GeoRing;
import com.bidforsure.tools.lead.enums.MatchingStopReason;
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
public class MatchItemResult {
    private Long leadItemId;
    private int mappedCount;
    private int matchRound;
    private GeoRing geoRing;
    private boolean brandRelaxed;
    private boolean matchingStopped;
    private MatchingStopReason matchingStopReason;
    private String message;
}
