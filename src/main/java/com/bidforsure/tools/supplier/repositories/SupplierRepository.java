package com.bidforsure.tools.supplier.repositories;

import com.bidforsure.tools.supplier.enums.RegistrationStep;
import com.bidforsure.tools.supplier.enums.VerificationStatus;
import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.users.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SupplierRepository extends JpaRepository<Supplier, Long> {
    Optional<Supplier> findByGstNumber(String gstNumber);
    Optional<Supplier> findByPanNumber(String panNumber);
    Optional<Supplier> findByUser(User user);
    List<Supplier> findByVerificationStatus(VerificationStatus status);
    List<Supplier> findByCurrentStep(RegistrationStep step);

    Optional<Supplier> findByUserAndSupplierId(User user, long supplierId);

    List<Supplier> findByIsDeletedFalseOrderByCreatedDateDesc();

    List<Supplier> findByVerificationStatusAndIsDeletedFalseOrderByCreatedDateDesc(VerificationStatus status);
}

