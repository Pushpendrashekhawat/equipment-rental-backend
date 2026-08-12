package com.bidforsure.tools.lead.dtos;

import com.bidforsure.tools.settings.dtos.AddressResponse;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AdminLeadDetailsResponse {
    private Long leadId;
    private String leadNumber;
    private String leadStatus;
    private Boolean adminCreated;
    private String createdDate;
    private String firstName;
    private String lastName;
    private String fullName;
    private String companyName;
    private String email;
    private String mobile;
    private String gstPan;
    private String projectName;
    private String projectType;
    private String shiftType;
    private Double shiftHrs;
    private String contractType;
    private Integer paymentTermDays;
    private Boolean isAdvanceIncluded;
    private Integer advanceRentMonths;
    private boolean foodIncluded;
    private boolean accommodationIncluded;
    private boolean operatorIncluded;
    private boolean fuelIncluded;
    private AddressResponse jobsiteAddress;
    private AddressResponse billingAddress;
    private boolean sameBillAddress;
    /** First item convenience fields (back-compat with existing admin list UI). */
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
    /** Number of supplier quote rows on this lead (any status). */
    private Long supplierQuoteCount;
    private List<AdminLeadItemSummary> items;
}
