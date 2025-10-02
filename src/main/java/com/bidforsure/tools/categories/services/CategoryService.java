package com.bidforsure.tools.categories.services;

import com.bidforsure.tools.categories.models.Category;
import com.bidforsure.tools.utils.SearchRequestModel;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface CategoryService {
    Category getByName(String trim);

    Page<Category> searchCategory(SearchRequestModel searchRequest);

    boolean addCategory(String categoryName, String categoryDesc, MultipartFile icon);

    Category getById(long categoryId);

    void deleteCategory(long categoryId);

    Page<Category> getAll(int start, int size);

    void update(Category category);
}
