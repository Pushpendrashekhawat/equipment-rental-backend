package com.bidforsure.tools.supplier.mapper;

import com.bidforsure.tools.supplier.dtos.SupplierBankDetailsDTO;
import com.bidforsure.tools.supplier.dtos.SupplierBankDetailsResponseDTO;
import com.bidforsure.tools.supplier.enums.AccountType;
import com.bidforsure.tools.supplier.models.SupplierBankDetails;

import java.time.LocalDateTime;

public class SupplierBankDetailsMapper {
    private SupplierBankDetailsMapper() {
    }

    public static SupplierBankDetails mapRequestDTOToSupplierBankDetails(SupplierBankDetailsDTO bankDetailsDTO) {
        SupplierBankDetails bankDetails = new SupplierBankDetails();
        bankDetails.setAccountHolderName(bankDetailsDTO.getAccountHolderName());
        bankDetails.setAccountNumber(bankDetailsDTO.getAccountNumber());
        bankDetails.setIfscCode(bankDetailsDTO.getIfscCode());
        bankDetails.setBankName(bankDetailsDTO.getBankName());
        bankDetails.setBranchName(bankDetailsDTO.getBranchName());
        bankDetails.setAccountType(AccountType.valueOf(bankDetailsDTO.getAccountType()));
        bankDetails.setIsVerified(false);
        bankDetails.setCreatedDate(LocalDateTime.now());
        bankDetails.setModifiedDate(LocalDateTime.now());
        return bankDetails;
    }

    public static SupplierBankDetailsResponseDTO mapSupplierBankDetailsToResponseDTO(SupplierBankDetails bankDetails) {
        return SupplierBankDetailsResponseDTO.builder()
            .bankDetailsId(bankDetails.getBankDetailId())
            .accountHolderName(bankDetails.getAccountHolderName())
            .accountNumber(bankDetails.getAccountNumber())
            .ifscCode(bankDetails.getIfscCode())
            .bankName(bankDetails.getBankName())
            .branchName(bankDetails.getBranchName())
            .accountType(bankDetails.getAccountType().name())
            .supplierId(bankDetails.getSupplier().getSupplierId())
            .build();
    }
}
