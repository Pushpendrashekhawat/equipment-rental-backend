package com.bidforsure.tools.products.services;

import com.bidforsure.tools.products.DTO.ProductModelsResponse;

import java.util.List;

public interface ProductModelService {
    List<String> getAllBrandNames(Long subCategoryId);

    List<ProductModelsResponse> getModelsByBrandNames(Long subCategoryId, String brandName);
}
