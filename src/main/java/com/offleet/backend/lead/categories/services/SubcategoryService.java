package com.offleet.backend.lead.categories.services;

import com.offleet.backend.lead.categories.models.Subcategory;
import com.offleet.backend.common.utils.SearchRequestModel;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface SubcategoryService {
    Subcategory getByName(String name);

    boolean addUpdate(String name, String description, long categoryId, MultipartFile image);

    Page<Subcategory> searchSubcategory(SearchRequestModel searchRequest);

    Subcategory getById(long id);

    Page<Subcategory> getByCategory(SearchRequestModel searchRequest);

    Page<Subcategory> getAll(int start, int size);

    Page<Subcategory> getAllByCategory(long categoryId,int start, int size);

    void deleteCategory(long subcategoryId);

    void update(Subcategory subcategory);

//    Integer getMinimumPriceForSubcategory(long subcategoryId);
}
