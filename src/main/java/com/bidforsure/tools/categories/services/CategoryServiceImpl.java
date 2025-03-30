package com.bidforsure.tools.categories.services;

import com.bidforsure.tools.categories.models.Category;
import com.bidforsure.tools.categories.repositories.CategoryRepo;
import com.bidforsure.tools.utils.FileUtils;
import com.bidforsure.tools.utils.SearchRequestModel;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

@Service
@AllArgsConstructor
@Slf4j
public class CategoryServiceImpl implements CategoryService {
    private CategoryRepo categoryRepo;

    @Override
    public Category getByName(String categoryName) {
        log.info("getByName {}",categoryName);
        return this.categoryRepo.findByName(categoryName);
    }

    @Override
    public Page<Category> searchCategory(SearchRequestModel searchRequest) {
        Pageable pageable = PageRequest.of(searchRequest.getStart(), searchRequest.getSize());
        if (searchRequest.getKeyword().isEmpty())
            return this.categoryRepo.findAllByOrderByName(pageable);
        else
            return this.categoryRepo.findAllByNameContainingIgnoreCaseOrderByName(searchRequest.getKeyword(), pageable);
    }

    @Override
    public boolean addCategory(String categoryName, String categoryDesc, MultipartFile icon) {
        try {
            Category newCategory = new Category();
            newCategory.setName(categoryName.trim());
            newCategory.setDescription(categoryDesc);
            if (icon != null) {
                newCategory.setImageName(categoryName + FileUtils.fileName(Objects.requireNonNull(icon.getOriginalFilename())));
                newCategory.setImageType(icon.getContentType());
                newCategory.setImage(FileUtils.compressFile(icon.getBytes()));
            }
            this.categoryRepo.save(newCategory);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    @Override
    public Category getById(long categoryId) {
        return this.categoryRepo.findById(categoryId).orElse(null);
    }

    @Override
    public void deleteCategory(long categoryId) {
        this.categoryRepo.deleteById(categoryId);
    }

    @Override
    public List<Category> getAll() {
        return this.categoryRepo.findAll();
    }
}
