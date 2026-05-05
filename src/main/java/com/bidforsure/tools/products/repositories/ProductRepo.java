package com.bidforsure.tools.products.repositories;

import com.bidforsure.tools.categories.models.Category;
import com.bidforsure.tools.categories.models.Subcategory;
import com.bidforsure.tools.products.models.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepo extends JpaRepository<Product,Long> {
    Page<Product> findAllByCategories(List<Category> categories, Pageable pageable);

    Page<Product> findAllBySubcategories(List<Subcategory> subcategories, Pageable pageable);
    
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);

    @Query("""
        SELECT DISTINCT p FROM Product p
        JOIN p.subcategories s
        WHERE s.id = :subcategoryId
          AND p.minCapacity IS NOT NULL AND p.maxCapacity IS NOT NULL
          AND :capacity >= p.minCapacity AND :capacity <= p.maxCapacity
        """)
    List<Product> findMatchingRangeForSubcategoryAndCapacity(
        @Param("subcategoryId") long subcategoryId,
        @Param("capacity") double capacity,
        Pageable pageable
    );
}
