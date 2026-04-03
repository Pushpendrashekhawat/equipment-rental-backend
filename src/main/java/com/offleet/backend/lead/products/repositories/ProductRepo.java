package com.offleet.backend.lead.products.repositories;

import com.offleet.backend.lead.categories.models.Category;
import com.offleet.backend.lead.categories.models.Subcategory;
import com.offleet.backend.lead.products.models.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepo extends JpaRepository<Product,Long> {
    Page<Product> findAllByCategories(List<Category> categories, Pageable pageable);

    Page<Product> findAllBySubcategories(List<Subcategory> subcategories, Pageable pageable);
    
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
