package com.bidforsure.tools.lead.dtos;

import com.bidforsure.tools.settings.dtos.AddressResponse;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AdminLeadDetailsResponse {
    private String leadNumber;
    private String fullName;
    private String email;
    private String mobile;
    private String gstPan;
    private String projectName;
    private String projectType;
    private String shiftType;
    private String contractType;
    private boolean foodIncluded;
    private boolean accommodationIncluded;
    private boolean operatorIncluded;
    private boolean fuelIncluded;
    private AddressResponse jobsiteAddress;
    private AddressResponse billingAddress;
    private boolean sameBillAddress;
    private String productName;
    private Integer quantity;
    private String jobStartDate;
    private String jobEndDate;
    private Double rentalCharge;
    private String rentalUnit;
    private String leadTitle;
    private String leadDescription;
    private String remarks;
    private String leadSource;
}
