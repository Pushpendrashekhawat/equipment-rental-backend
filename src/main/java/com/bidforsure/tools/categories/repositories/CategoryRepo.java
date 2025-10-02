package com.bidforsure.tools.categories.repositories;

import com.bidforsure.tools.categories.models.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepo extends JpaRepository<Category, Long> {
    Category findByName(String categoryName);

    Page<Category> findAllByOrderByName(Pageable pageable);

    Page<Category> findAllByNameContainingIgnoreCaseOrderByName(String keyword, Pageable pageable);
}
