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
import java.util.Objects;

@Service
@AllArgsConstructor
public class SubcategoryServiceImpl implements SubcategoryService {
    private SubcategoryRepo subcategoryRepo;


    public Subcategory getByName(String name) {
        return this.subcategoryRepo.findByName(name);
    }

    @Override
    public boolean addUpdate(String name, String description, long categoryId, MultipartFile image) {
        try {
            Subcategory subcategory = new Subcategory();
            subcategory.setName(name.trim());
            subcategory.setDescription(description.trim());
            subcategory.setCategory(new Category(categoryId));
            subcategory.setImageName("subcategory" + FileUtils.fileName(Objects.requireNonNull(image.getOriginalFilename())));
            subcategory.setImageType(image.getContentType());
            subcategory.setImage(FileUtils.compressFile(image.getBytes()));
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
            return this.subcategoryRepo.findAllByNameContainingIgnoreCase(searchRequest.getKeyword(), pageable);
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
    public Page<Subcategory> getAll(int start, int size) {
        Pageable pageable = PageRequest.of(start,size);
        return this.subcategoryRepo.findAll(pageable);
    }

    @Override
    public Page<Subcategory> getAllByCategory(long categoryId,int start, int size) {
        Pageable pageable = PageRequest.of(start,size);
        return this.subcategoryRepo.findAllByCategory(new Category(categoryId), pageable);
    }

    @Override
    public void deleteCategory(long subcategoryId) {
        this.subcategoryRepo.deleteById(subcategoryId);
    }

    @Override
    public void update(Subcategory subcategory) {
        this.subcategoryRepo.save(subcategory);
    }

    @Override
    public Integer getMinimumPriceForSubcategory(long subcategoryId) {
        return this.subcategoryRepo.findMinimumDailyPriceBySubcategoryId(subcategoryId);
    }
}
