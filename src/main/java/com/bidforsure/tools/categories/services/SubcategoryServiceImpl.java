package com.bidforsure.tools.categories.services;

import com.bidforsure.tools.categories.models.Category;
import com.bidforsure.tools.categories.models.Subcategory;
import com.bidforsure.tools.categories.repositories.SubcategoryRepo;
import com.bidforsure.tools.utils.FileUtils;
import com.bidforsure.tools.utils.SearchRequestModel;
import lombok.AllArgsConstructor;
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
public class SubcategoryServiceImpl implements SubcategoryService {
    private SubcategoryRepo subcategoryRepo;

    @Override
    public Subcategory getByName(String subcategoryName) {
        return this.subcategoryRepo.findBySubcategoryName(subcategoryName);
    }

    @Override
    public boolean addUpdate(String subcategoryName, String subcategoryDesc, long categoryId, MultipartFile icon) {
        try {
            Subcategory subcategory = new Subcategory();
            subcategory.setSubcategoryName(subcategoryName.trim());
            subcategory.setSubcategoryDesc(subcategoryDesc.trim());
            subcategory.setCategory(new Category(categoryId));
            subcategory.setFileName("subcategory" + FileUtils.fileName(Objects.requireNonNull(icon.getOriginalFilename())));
            subcategory.setFileType(icon.getContentType());
            subcategory.setFile(FileUtils.compressFile(icon.getBytes()));
            this.subcategoryRepo.save(subcategory);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    @Override
    public Page<Subcategory> searchSubcategory(SearchRequestModel searchRequest) {
        Pageable pageable = PageRequest.of(searchRequest.getStart(), searchRequest.getSize());
        if (searchRequest.getKeyword().isEmpty())
            return this.subcategoryRepo.findAll(pageable);
        else
            return this.subcategoryRepo.findAllBySubcategoryNameContainingIgnoreCase(searchRequest.getKeyword(), pageable);
    }

    @Override
    public Subcategory getById(long subcategoryId) {
        return this.subcategoryRepo.findById(subcategoryId).orElse(null);
    }

    @Override
    public Page<Subcategory> getByCategory(SearchRequestModel searchRequest) {
        Pageable pageable = PageRequest.of(searchRequest.getStart(), searchRequest.getSize());
        return this.subcategoryRepo.findAllByCategory(new Category(searchRequest.getCategoryId()), pageable);
    }

    @Override
    public List<Subcategory> getAll() {
        return this.subcategoryRepo.findAll();
    }

    @Override
    public List<Subcategory> getAllByCategory(long categoryId) {
        return this.subcategoryRepo.findAllByCategory(new Category(categoryId));
    }
}
