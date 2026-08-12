package com.bidforsure.tools.supplier.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SupplierOnboardingStepDTO {
    private long supplierId;
    private String currentStep; // MOBILE, GST, BUSINESS, CATEGORY, DASHBOARD, BANK_DETAILS, EQUIPMENT
    private Integer profileCompletionPercentage;
    private String phoneNumber;
    private String businessName;
    private String gstNumber;
    private Boolean gstVerified;
    private String registeredAddress;
}

