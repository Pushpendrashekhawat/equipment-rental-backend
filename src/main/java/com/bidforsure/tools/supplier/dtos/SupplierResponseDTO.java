package com.bidforsure.tools.supplier.dtos;

import com.bidforsure.tools.supplier.enums.VerificationStatus;
import com.bidforsure.tools.supplier.enums.BusinessType;
import com.bidforsure.tools.supplier.enums.RegistrationStep;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SupplierResponseDTO {
    private long supplierId;
    private String businessName;
    private BusinessType businessType;
    private String gstNumber;
    private Boolean gstVerified;
    private String panNumber;
    private String registeredAddress;
    private VerificationStatus verificationStatus;
    private Integer profileCompletionPercentage;
    private Boolean isActive;
    private RegistrationStep currentStep;
    private LocalDateTime createdDate;
    private LocalDateTime modifiedDate;
    private String phoneNumber;
    private String email;
    private String fullName;
    private String token;
}

