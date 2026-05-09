package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.supplier.dtos.SupplierBankDetailsDTO;
import com.bidforsure.tools.supplier.dtos.SupplierBankDetailsResponseDTO;
import com.bidforsure.tools.supplier.enums.AccountType;
import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.supplier.models.SupplierBankDetails;
import com.bidforsure.tools.supplier.repositories.SupplierBankDetailsRepository;
import com.bidforsure.tools.supplier.repositories.SupplierRepository;
import com.bidforsure.tools.users.models.User;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@AllArgsConstructor
@Slf4j
public class SupplierBankDetailsServiceImpl implements SupplierBankDetailsService {

    private final SupplierBankDetailsRepository bankDetailsRepository;
    private final SupplierRepository supplierRepository;

    @Override
    @Transactional
    public SupplierBankDetailsResponseDTO saveBankDetails(User user, SupplierBankDetailsDTO bankDetailsDTO) {
        log.info("Saving bank details for supplier: {}", user.getPhoneNumber());

        // Check if supplier exists
        Supplier supplier = supplierRepository.findByUser(user)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));

        // Check if account number already exists
        if (bankDetailsRepository.findByAccountNumber(bankDetailsDTO.getAccountNumber()).isPresent() || supplier.getBankDetails() != null) {
            throw new RuntimeException("Account Details already registered");
        }

        SupplierBankDetails bankDetails = new SupplierBankDetails();
        bankDetails.setSupplier(supplier);
        bankDetails.setAccountHolderName(bankDetailsDTO.getAccountHolderName());
        bankDetails.setAccountNumber(bankDetailsDTO.getAccountNumber());
        bankDetails.setIfscCode(bankDetailsDTO.getIfscCode());
        bankDetails.setBankName(bankDetailsDTO.getBankName());
        bankDetails.setBranchName(bankDetailsDTO.getBranchName());
        bankDetails.setAccountType(AccountType.valueOf(bankDetailsDTO.getAccountType()));
        bankDetails.setIsVerified(false);
        bankDetails.setCreatedDate(LocalDateTime.now());
        bankDetails.setModifiedDate(LocalDateTime.now());

        SupplierBankDetails saved = bankDetailsRepository.save(bankDetails);
        log.info("Bank details saved for supplier: {}", supplier.getSupplierId());
        return mapSupplierBankDetailsToDTO(saved);
    }

    @Override
    public SupplierBankDetailsResponseDTO getBankDetails(User user) {
        Supplier supplier = supplierRepository.findByUser(user)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));
        SupplierBankDetails bankDetails = bankDetailsRepository.findBySupplier(supplier)
            .orElseThrow(() -> new RuntimeException("Bank details not found for supplier"));
        return mapSupplierBankDetailsToDTO(bankDetails);
    }

    @Override
    @Transactional
    public SupplierBankDetailsResponseDTO updateBankDetails(User user, SupplierBankDetailsDTO bankDetailsDTO) {
        Supplier supplier = supplierRepository.findByUser(user).orElseThrow(() -> new RuntimeException("Supplier not found"));
        SupplierBankDetails bankDetails = Optional.of(supplier.getBankDetails()).orElseThrow(() -> new RuntimeException("Bank details not found"));

        bankDetails.setAccountNumber(bankDetailsDTO.getAccountNumber());
        bankDetails.setAccountHolderName(bankDetailsDTO.getAccountHolderName());
        bankDetails.setIfscCode(bankDetailsDTO.getIfscCode());
        bankDetails.setBankName(bankDetailsDTO.getBankName());
        bankDetails.setBranchName(bankDetailsDTO.getBranchName());
        bankDetails.setAccountType(AccountType.valueOf(bankDetailsDTO.getAccountType()));
        bankDetails.setModifiedDate(LocalDateTime.now());

        SupplierBankDetails updated = bankDetailsRepository.save(bankDetails);
        log.info("Bank details updated: {}", bankDetails.getBankDetailId());
        return mapSupplierBankDetailsToDTO(updated);
    }

    @Override
    @Transactional
    public void deleteBankDetails(long bankDetailId) {
        log.info("Deleting bank details: {}", bankDetailId);

        SupplierBankDetails bankDetails = bankDetailsRepository.findById(bankDetailId)
            .orElseThrow(() -> new RuntimeException("Bank details not found"));

        bankDetailsRepository.delete(bankDetails);
        log.info("Bank details deleted: {}", bankDetailId);
    }

    private SupplierBankDetailsResponseDTO mapSupplierBankDetailsToDTO(SupplierBankDetails bankDetails) {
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

