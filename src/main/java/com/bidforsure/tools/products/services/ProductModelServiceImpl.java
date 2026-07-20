package com.bidforsure.tools.products.services;

import com.bidforsure.tools.products.DTO.ProductModelsResponse;
import com.bidforsure.tools.products.models.ProductModels;
import com.bidforsure.tools.products.repositories.ProductModelsRepo;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@AllArgsConstructor
public class ProductModelServiceImpl implements ProductModelService{
    private ProductModelsRepo productModelsRepo;

    @Override
    public List<String> getAllBrandNames(Long subCategoryId) {
        List<ProductModels> productModelsList = productModelsRepo.findBySubcategoryId(subCategoryId);
        if(productModelsList.isEmpty()) {
            return Collections.emptyList();
        }
        return productModelsList.stream().map(model -> model.getBrandName()).distinct().toList();
    }

    @Override
    public List<ProductModelsResponse> getModelsByBrandNames(Long subCategoryId, String brandName) {
        List<ProductModels> productModelsList = productModelsRepo.findBySubcategoryIdAndBrandName(subCategoryId, brandName);
        if(productModelsList.isEmpty()) {
            return Collections.emptyList();
        }
        return productModelsList.stream().map(model -> ProductModelsResponse.builder().modelNumber(model.getModelNumber()).id(model.getId()).brandName(model.getBrandName()).build()).distinct().toList();
    }
}
