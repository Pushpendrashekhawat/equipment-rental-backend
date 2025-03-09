package com.bidforsure.tools.categories.repositories;

import com.bidforsure.tools.categories.models.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepo extends JpaRepository<Category, Long> {
    Category findByCategoryName(String categoryName);

    Page<Category> findAllByOrderByCategoryName(Pageable pageable);

    Page<Category> findAllByCategoryNameContainingIgnoreCaseOrderByCategoryName(String keyword, Pageable pageable);
}
