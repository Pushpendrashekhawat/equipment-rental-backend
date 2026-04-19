package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.supplier.dtos.SupplierBankDetailsDTO;
import com.bidforsure.tools.supplier.models.SupplierBankDetails;

import java.util.Optional;

public interface SupplierBankDetailsService {
    SupplierBankDetailsDTO saveBankDetails(long supplierId, SupplierBankDetailsDTO bankDetailsDTO);
    SupplierBankDetailsDTO getBankDetails(long supplierId);
    SupplierBankDetailsDTO updateBankDetails(long bankDetailId, SupplierBankDetailsDTO bankDetailsDTO);
    void deleteBankDetails(long bankDetailId);
    Optional<SupplierBankDetails> findByAccountNumber(String accountNumber);
}

