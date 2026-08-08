package com.bidforsure.tools.lead.dtos;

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
public class MatchActionResponse {
    private Long leadId;
    private String leadStatus;
    private String message;
    private List<MatchItemResult> items;
}
