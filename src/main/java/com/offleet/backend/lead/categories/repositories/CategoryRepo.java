package com.offleet.backend.lead.categories.repositories;

import com.offleet.backend.lead.categories.models.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepo extends JpaRepository<Category, Long> {
    Category findByName(String categoryName);

    Page<Category> findAllByOrderByName(Pageable pageable);

    Page<Category> findAllByNameContainingIgnoreCaseOrderByName(String keyword, Pageable pageable);
}
