package com.bidforsure.tools.supplier.repositories;

import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.supplier.models.SupplierEquipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

import java.util.List;

@Repository
public interface SupplierEquipmentRepository extends JpaRepository<SupplierEquipment, Long> {
    List<SupplierEquipment> findBySupplier(Supplier supplier);
    Optional<SupplierEquipment> findByEquipmentIdAndSupplier(Long equipmentId, Supplier supplier);
}

