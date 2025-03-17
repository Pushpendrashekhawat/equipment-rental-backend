package com.bidforsure.tools.categories.repositories;

import com.bidforsure.tools.categories.models.Category;
import com.bidforsure.tools.categories.models.Subcategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubcategoryRepo extends JpaRepository<Subcategory, Long> {
    Subcategory findBySubcategoryName(String subcategoryName);

    Page<Subcategory> findAllBySubcategoryNameContainingIgnoreCase(String keyword, Pageable pageable);

    Page<Subcategory> findAllByCategory(Category category, Pageable pageable);
    List<Subcategory> findAllByCategory(Category category);
}
