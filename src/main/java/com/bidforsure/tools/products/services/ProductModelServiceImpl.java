package com.bidforsure.tools.products.services;

import com.bidforsure.tools.products.DTO.ProductModelsResponse;
import com.bidforsure.tools.products.enums.MasterEquipmentStatus;
import com.bidforsure.tools.products.models.MasterEquipment;
import com.bidforsure.tools.products.repositories.MasterEquipmentRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@AllArgsConstructor
public class ProductModelServiceImpl implements ProductModelService{
    private MasterEquipmentRepository masterEquipmentRepository;

    @Override
    public List<String> getAllBrandNames(Long subCategoryId) {
        List<MasterEquipment> productList = masterEquipmentRepository.findBySubcategoryIdAndStatus(subCategoryId, MasterEquipmentStatus.VERIFIED);
        if(productList.isEmpty()) {
            return Collections.emptyList();
        }
        return productList.stream().map(MasterEquipment::getBrand).distinct().toList();
    }

    @Override
    public List<ProductModelsResponse> getModelsByBrandNames(Long subCategoryId, String brandName) {
        List<MasterEquipment> productList = masterEquipmentRepository.findBySubcategoryIdAndBrandAndStatus(subCategoryId, brandName, MasterEquipmentStatus.VERIFIED);
        if(productList.isEmpty()) {
            return Collections.emptyList();
        }
        return productList.stream().map(model -> ProductModelsResponse.builder().modelNumber(model.getModel()).id(model.getId()).brandName(model.getBrand()).build()).distinct().toList();
    }
}
