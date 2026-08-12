package com.bidforsure.tools.supplier.repositories;

import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.supplier.models.SupplierBankDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SupplierBankDetailsRepository extends JpaRepository<SupplierBankDetails, Long> {
    Optional<SupplierBankDetails> findBySupplier(Supplier supplier);
    Optional<SupplierBankDetails> findByAccountNumber(String accountNumber);
}

