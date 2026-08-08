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

    /**
     * Eligible equipment for matching with hard availability + optional verified-supplier /
     * verified-equipment filters.
     * When {@code requireMinQuantity} is false, quantity is not hard-filtered (partial qty allowed).
     */
    @Query("SELECT se FROM SupplierEquipment se " +
           "JOIN FETCH se.supplier s " +
           "LEFT JOIN FETCH se.currentLocationAddress " +
           "LEFT JOIN FETCH s.registeredAddress " +
           "WHERE se.masterEquipment = :masterEquipment " +
           "AND se.isDeleted = false " +
           "AND se.isAvailable = true " +
           "AND s.isActive = true " +
           "AND s.isDeleted = false " +
           "AND (:requireMinQuantity = false OR se.quantity >= :minQuantity) " +
           "AND (:verifiedOnly = false OR s.verificationStatus = :verifiedStatus) " +
           "AND (:verifiedEquipmentOnly = false OR se.isVerified = true)")
    List<SupplierEquipment> findEligibleEquipmentByTypeAndQuantity(
        @Param("masterEquipment") MasterEquipment masterEquipment,
        @Param("minQuantity") Integer minQuantity,
        @Param("requireMinQuantity") boolean requireMinQuantity,
        @Param("verifiedOnly") boolean verifiedOnly,
        @Param("verifiedStatus") com.bidforsure.tools.supplier.enums.VerificationStatus verifiedStatus,
        @Param("verifiedEquipmentOnly") boolean verifiedEquipmentOnly);

    /**
     * Eligible equipment for matching — availability is not hard-filtered (ops: often stale).
     * When {@code requireMinQuantity} is false, quantity is not hard-filtered (partial qty allowed).
     */
    @Query("SELECT se FROM SupplierEquipment se " +
           "JOIN FETCH se.supplier s " +
           "LEFT JOIN FETCH se.currentLocationAddress " +
           "LEFT JOIN FETCH s.registeredAddress " +
           "WHERE se.masterEquipment = :masterEquipment " +
           "AND se.isDeleted = false " +
           "AND s.isActive = true " +
           "AND s.isDeleted = false " +
           "AND (:requireMinQuantity = false OR se.quantity >= :minQuantity) " +
           "AND (:verifiedOnly = false OR s.verificationStatus = :verifiedStatus) " +
           "AND (:verifiedEquipmentOnly = false OR se.isVerified = true)")
    List<SupplierEquipment> findEligibleEquipmentByTypeAndQuantitySoftAvailability(
        @Param("masterEquipment") MasterEquipment masterEquipment,
        @Param("minQuantity") Integer minQuantity,
        @Param("requireMinQuantity") boolean requireMinQuantity,
        @Param("verifiedOnly") boolean verifiedOnly,
        @Param("verifiedStatus") com.bidforsure.tools.supplier.enums.VerificationStatus verifiedStatus,
        @Param("verifiedEquipmentOnly") boolean verifiedEquipmentOnly);
}

