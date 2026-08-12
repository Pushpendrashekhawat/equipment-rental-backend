package com.bidforsure.tools.categories.repositories;

import com.bidforsure.tools.categories.models.Category;
import com.bidforsure.tools.categories.models.Subcategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SubcategoryRepo extends JpaRepository<Subcategory, Long> {
    Subcategory findByName(String subcategoryName);

    Page<Subcategory> findAllByNameContainingIgnoreCase(String keyword, Pageable pageable);

    Page<Subcategory> findAllByCategory(Category category, Pageable pageable);
    List<Subcategory> findAllByCategory(Category category);

    @Query("SELECT s FROM Subcategory s LEFT JOIN FETCH s.products p LEFT JOIN FETCH p.prices WHERE s.id = :subcategoryId")
    Optional<Subcategory> findByIdWithProductsAndPrices(@Param("subcategoryId") Long subcategoryId);

    @Query("SELECT MIN(pp.amountDaily) FROM Subcategory s " +
           "JOIN s.products p " +
           "JOIN p.prices pp " +
           "WHERE s.id = :subcategoryId AND pp.amountDaily > 0")
    Integer findMinimumDailyPriceBySubcategoryId(@Param("subcategoryId") Long subcategoryId);

    @Query("SELECT s FROM Subcategory s where s.id IN :subcategoryIds")
    List<Subcategory> findSubCategoryBySubcategoryIds(@Param("subcategoryIds") List<Long> subcategoryIds);
}
