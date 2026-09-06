package com.bidforsure.tools.supplier.dtos;

import com.bidforsure.tools.supplier.enums.BusinessType;
import com.bidforsure.tools.supplier.enums.RegistrationStep;
import com.bidforsure.tools.supplier.enums.VerificationStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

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
    private Boolean isRegistered;
    private String panNumber;
    private String registeredAddress;
    private VerificationStatus verificationStatus;
    private String verificationNotes;
    private Integer profileCompletionPercentage;
    private Boolean isActive;
    private Boolean isBankDetailsAdded;
    private Boolean isBusinessDetailsAdded;
    private Boolean isEquipmentAdded;
    private Boolean isEquipmentDocumentsAdded;
    private Boolean isEquipmentImagesAdded;
    private Long supplierUnreadLeadsCount;
    private RegistrationStep currentStep;
    private String phoneNumber;
    private String email;
    private String fullName;
    private String token;
    private String createdDate;
    private List<SupplierSubCategoryDTO> subcategoryList;
    private SupplierBankDetailsResponseDTO supplierBankDetailsDTO;
    private List<SupplierEquipmentDTO> equipmentList;
}

