package com.bidforsure.tools.lead.dtos;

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
public class NonQualifyRequest {
    /** Optional ops note stored on the lead remarks when non-qualifying. */
    private String remarks;
}
