package com.bidforsure.tools.lead.dtos;

import com.bidforsure.tools.settings.dtos.AddressRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateLeadRequest {

    @NotBlank
    private String firstName;
    private String lastName;
    /** Customer / company name (stored on renter user as businessName). */
    private String companyName;
    @Email
    private String email;
    @NotBlank
    private String mobile;
    @Pattern(regexp = "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z]{1}[1-9A-Z]{1}Z[0-9A-Z]{1}$", message = "Invalid GST number")
    private String gst;
    private String projectName;
    private String projectType;
    private String shiftType;
    /**
     * Shift length in hours (e.g. 8 or 10)
     */
    private Double shiftHrs;
    private String contractType;
    private boolean foodIncluded;
    private boolean accommodationIncluded;
    private boolean operatorIncluded;
    private boolean fuelIncluded;
    private Integer advanceRentMonths;
    private Boolean isAdvanceIncluded;
    private Integer paymentTermDays;
    private Double rentalCharge;
    private String rentalUnit;
    private String leadTitle;
    private String leadDescription;
    private String remarks;
    private boolean gstIncluded;
    private String leadSource;
    private Double totalGst;
    private Double subTotal;
    private Double totalAmountPay;
    private Double partialAmount;
    private boolean isPartial;
    @Valid
    @NotNull
    private AddressRequest jobsiteAddress;
    private AddressRequest billingAddress;
    private boolean sameBillAddress;
    @Valid
    @NotEmpty
    private List<CreateLeadItemRequest> items;
}
