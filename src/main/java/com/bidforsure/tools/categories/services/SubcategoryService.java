package com.bidforsure.tools.categories.services;

import com.bidforsure.tools.categories.models.Subcategory;
import com.bidforsure.tools.utils.SearchRequestModel;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface SubcategoryService {
    Subcategory getByName(String subcategoryName);

    boolean addUpdate(String subcategoryName, String subcategoryDesc, long categoryId, MultipartFile icon);

    Page<Subcategory> searchSubcategory(SearchRequestModel searchRequest);

    Subcategory getById(long subcategoryId);

    Page<Subcategory> getByCategory(SearchRequestModel searchRequest);

    List<Subcategory> getAll();

    List<Subcategory> getAllByCategory(long categoryId);
}
