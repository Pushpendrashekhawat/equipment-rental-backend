package com.bidforsure.tools.supplier.repositories;

import com.bidforsure.tools.supplier.models.SupplierEquipment;
import com.bidforsure.tools.supplier.models.SupplierEquipmentPricing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SupplierEquipmentPricingRepository extends JpaRepository<SupplierEquipmentPricing, Long> {
    List<SupplierEquipmentPricing> findByEquipment(SupplierEquipment equipment);
    List<SupplierEquipmentPricing> findByEquipmentAndIsActive(SupplierEquipment equipment, Boolean isActive);
}

