package com.bidforsure.tools.products.repositories;

import com.bidforsure.tools.products.models.ProductModels;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductModelsRepo extends JpaRepository<ProductModels,Long> {
    List<ProductModels> findByBrandName(String brandName);

    // Find all models by subcategory id
    List<ProductModels> findBySubcategoryId(Long subcategoryId);

    // Find all models by subcategory id and brand name
    List<ProductModels> findBySubcategoryIdAndBrandName(Long subcategoryId, String brandName);
}
