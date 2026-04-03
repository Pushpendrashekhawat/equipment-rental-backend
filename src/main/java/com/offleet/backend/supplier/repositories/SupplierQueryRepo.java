package com.offleet.backend.supplier.repositories;

import com.offleet.backend.supplier.models.SupplierQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupplierQueryRepo extends JpaRepository<SupplierQuery, Long> {
    Page<SupplierQuery> findByFullNameContainingIgnoreCaseOrCompanyNameContainingIgnoreCaseOrEquipmentTypeContainingIgnoreCase(
            String fullName, String companyName, String equipmentType, Pageable pageable);
}
