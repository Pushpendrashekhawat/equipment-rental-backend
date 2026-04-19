package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.supplier.dtos.SupplierBankDetailsDTO;
import com.bidforsure.tools.supplier.enums.AccountType;
import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.supplier.models.SupplierBankDetails;
import com.bidforsure.tools.supplier.repositories.SupplierBankDetailsRepository;
import com.bidforsure.tools.supplier.repositories.SupplierRepository;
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
    public SupplierBankDetailsDTO saveBankDetails(long supplierId, SupplierBankDetailsDTO bankDetailsDTO) {
        log.info("Saving bank details for supplier: {}", supplierId);

        // Check if supplier exists
        Supplier supplier = supplierRepository.findById(supplierId)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));

        // Check if account number already exists
        if (bankDetailsRepository.findByAccountNumber(bankDetailsDTO.getAccountNumber()).isPresent()) {
            throw new RuntimeException("Account number already registered");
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
        log.info("Bank details saved for supplier: {}", supplierId);
        return mapToDTO(saved);
    }

    @Override
    public SupplierBankDetailsDTO getBankDetails(long supplierId) {
        log.info("Fetching bank details for supplier: {}", supplierId);

        Supplier supplier = supplierRepository.findById(supplierId)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));

        SupplierBankDetails bankDetails = bankDetailsRepository.findBySupplier(supplier)
            .orElseThrow(() -> new RuntimeException("Bank details not found for supplier"));

        return mapToDTO(bankDetails);
    }

    @Override
    @Transactional
    public SupplierBankDetailsDTO updateBankDetails(long bankDetailId, SupplierBankDetailsDTO bankDetailsDTO) {
        log.info("Updating bank details: {}", bankDetailId);

        SupplierBankDetails bankDetails = bankDetailsRepository.findById(bankDetailId)
            .orElseThrow(() -> new RuntimeException("Bank details not found"));

        bankDetails.setAccountHolderName(bankDetailsDTO.getAccountHolderName());
        bankDetails.setIfscCode(bankDetailsDTO.getIfscCode());
        bankDetails.setBankName(bankDetailsDTO.getBankName());
        bankDetails.setBranchName(bankDetailsDTO.getBranchName());
        bankDetails.setAccountType(AccountType.valueOf(bankDetailsDTO.getAccountType()));
        bankDetails.setModifiedDate(LocalDateTime.now());

        SupplierBankDetails updated = bankDetailsRepository.save(bankDetails);
        log.info("Bank details updated: {}", bankDetailId);
        return mapToDTO(updated);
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

    @Override
    public Optional<SupplierBankDetails> findByAccountNumber(String accountNumber) {
        return bankDetailsRepository.findByAccountNumber(accountNumber);
    }

    private SupplierBankDetailsDTO mapToDTO(SupplierBankDetails bankDetails) {
        SupplierBankDetailsDTO dto = new SupplierBankDetailsDTO();
        dto.setAccountHolderName(bankDetails.getAccountHolderName());
        dto.setAccountNumber(bankDetails.getAccountNumber());
        dto.setIfscCode(bankDetails.getIfscCode());
        dto.setBankName(bankDetails.getBankName());
        dto.setBranchName(bankDetails.getBranchName());
        dto.setAccountType(bankDetails.getAccountType().toString());
        return dto;
    }
}

