package com.bidforsure.tools.lead.dtos;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateLeadResponse {
    private Long leadId;
    private String leadNumber;
    private String bankReferenceId;
    private String bankPaymentLink;
    private String status;
    private String message;
}
