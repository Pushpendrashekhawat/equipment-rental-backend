package com.bidforsure.tools.products.repositories;

import com.bidforsure.tools.products.enums.MasterEquipmentStatus;
import com.bidforsure.tools.products.models.MasterEquipment;
import com.bidforsure.tools.products.models.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MasterEquipmentRepository extends JpaRepository<MasterEquipment, Long> {

    Optional<MasterEquipment> findByNormalizedKeyAndIsDeletedFalse(String normalizedKey);

    /**
     * Find all master equipment items for a specific product.
     * Used for product-based lead-supplier matching.
     *
     * @param product The product to find equipment for
     * @return List of all non-deleted master equipment for this product
     */
    @Query("SELECT me FROM MasterEquipment me WHERE me.product = :product AND me.isDeleted = false")
    List<MasterEquipment> findByProduct(@Param("product") Product product);

    // Find all models by subcategory id
    List<MasterEquipment> findBySubcategoryIdAndStatus(Long subcategoryId, MasterEquipmentStatus status);

    // Find all models by subcategory id and brand name
    List<MasterEquipment> findBySubcategoryIdAndBrandAndStatus(Long subcategoryId, String brandName, MasterEquipmentStatus status);
}
