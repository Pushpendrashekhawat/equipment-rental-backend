package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.supplier.dtos.SupplierBankDetailsDTO;
import com.bidforsure.tools.supplier.dtos.SupplierBankDetailsResponseDTO;
import com.bidforsure.tools.supplier.models.SupplierBankDetails;
import com.bidforsure.tools.users.models.User;

import java.util.Optional;

public interface SupplierBankDetailsService {
    SupplierBankDetailsResponseDTO saveBankDetails(User user, SupplierBankDetailsDTO bankDetailsDTO);
    SupplierBankDetailsResponseDTO getBankDetails(User user);
    SupplierBankDetailsResponseDTO updateBankDetails(User user, SupplierBankDetailsDTO bankDetailsDTO);
    void deleteBankDetails(long bankDetailId);
}

