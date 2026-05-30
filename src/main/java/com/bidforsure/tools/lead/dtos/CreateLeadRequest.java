package com.bidforsure.tools.lead.dtos;

import com.bidforsure.tools.settings.dtos.AddressRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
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
    @NotBlank
    private String lastName;

    @Email
    private String email;

    @NotBlank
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
    private Integer advanceRentMonths;
    private Integer paymentTermDays;
    private boolean sameBillAddress;

    private Double rentalCharge;
    private Double totalGst;
    private Double subTotal;
    private Double totalAmountPay;
    private Double partialAmount;
    private boolean isPartial;
    @Valid
    @NotNull
    private AddressRequest jobsiteAddress;
    private AddressRequest billingAddress;
    @Valid
    @NotEmpty
    private List<CreateLeadItemRequest> items;
}
