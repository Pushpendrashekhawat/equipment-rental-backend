package com.bidforsure.tools.supplier.repositories;

import com.bidforsure.tools.products.models.MasterEquipment;
import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.supplier.models.SupplierEquipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SupplierEquipmentRepository extends JpaRepository<SupplierEquipment, Long> {
    List<SupplierEquipment> findBySupplier(Supplier supplier);

    Optional<SupplierEquipment> findByEquipmentIdAndSupplier(Long equipmentId, Supplier supplier);

    /**
     * Find all available supplier equipment matching a specific master equipment type.
     * Filters by: availability, verification, deletion status, and supplier active status.
     */
    @Query("SELECT se FROM SupplierEquipment se WHERE se.masterEquipment = :masterEquipment " +
           "AND se.isAvailable = true " +
           "AND se.isDeleted = false " +
           "AND se.supplier.isActive = true " +
           "AND se.supplier.isDeleted = false")
    List<SupplierEquipment> findAvailableEquipmentByType(@Param("masterEquipment") MasterEquipment masterEquipment);

    /**
     * Find available supplier equipment with minimum quantity.
     */
    @Query("SELECT se FROM SupplierEquipment se WHERE se.masterEquipment = :masterEquipment " +
           "AND se.quantity >= :minQuantity " +
           "AND se.isAvailable = true " +
           "AND se.isDeleted = false " +
           "AND se.supplier.isActive = true")
    List<SupplierEquipment> findAvailableEquipmentByTypeAndQuantity(@Param("masterEquipment") MasterEquipment masterEquipment, @Param("minQuantity") Integer minQuantity);
}

