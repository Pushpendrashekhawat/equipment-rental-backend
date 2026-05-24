package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.supplier.dtos.SupplierBankDetailsDTO;
import com.bidforsure.tools.supplier.dtos.SupplierBankDetailsResponseDTO;
import com.bidforsure.tools.supplier.enums.AccountType;
import com.bidforsure.tools.supplier.mapper.SupplierBankDetailsMapper;
import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.supplier.models.SupplierBankDetails;
import com.bidforsure.tools.supplier.repositories.SupplierBankDetailsRepository;
import com.bidforsure.tools.supplier.repositories.SupplierRepository;
import com.bidforsure.tools.supplier.util.SupplierUtil;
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
        Supplier supplier = supplierRepository.findByUser(user)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));
        if (bankDetailsRepository.findByAccountNumber(bankDetailsDTO.getAccountNumber()).isPresent() || supplier.getBankDetails() != null) {
            throw new RuntimeException("Account Details already registered");
        }
        SupplierBankDetails bankDetails = SupplierBankDetailsMapper.mapRequestDTOToSupplierBankDetails(bankDetailsDTO);
        bankDetails.setSupplier(supplier);
        SupplierBankDetails saved = bankDetailsRepository.save(bankDetails);
        SupplierUtil.setProfileCompletion(supplier);
        supplierRepository.save(supplier);
        log.info("Bank details saved for supplier: {}", supplier.getSupplierId());
        return SupplierBankDetailsMapper.mapSupplierBankDetailsToResponseDTO(saved);
    }

    @Override
    public SupplierBankDetailsResponseDTO getBankDetails(User user) {
        Supplier supplier = supplierRepository.findByUser(user)
            .orElseThrow(() -> new RuntimeException("Supplier not found"));
        SupplierBankDetails bankDetails = bankDetailsRepository.findBySupplier(supplier)
            .orElseThrow(() -> new RuntimeException("Bank details not found for supplier"));
        return SupplierBankDetailsMapper.mapSupplierBankDetailsToResponseDTO(bankDetails);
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
        return SupplierBankDetailsMapper.mapSupplierBankDetailsToResponseDTO(updated);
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
}

