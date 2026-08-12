package com.bidforsure.tools.lead.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CreateLeadResponse {
    private Long leadId;
    private String leadNumber;
    private String bankReferenceId;
    private String bankPaymentLink;
    private String status;
    private String message;
}
