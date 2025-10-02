package com.bidforsure.tools.categories.controllers;

import com.bidforsure.tools.categories.models.Category;
import com.bidforsure.tools.categories.models.CategoryModel;
import com.bidforsure.tools.categories.services.CategoryService;
import com.bidforsure.tools.utils.FileUtils;
import com.bidforsure.tools.utils.ResponseModel;
import com.bidforsure.tools.utils.SearchRequestModel;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("category")
@AllArgsConstructor
@Slf4j
public class CategoryController {
    private CategoryService categoryService;
    private ModelMapper mapper;

    @PostMapping("add")
    ResponseEntity<?> createCategory(@RequestParam String name, @RequestParam String description, @RequestParam MultipartFile image) {
        log.info("createCategory");
        if (name == null || name.isEmpty())
            return ResponseModel.error("Category Name should not be empty");

        Category existingCategory = this.categoryService.getByName(name.trim());
        if (existingCategory != null)
            return ResponseModel.error("Category Name already existed");
        boolean isAdded = this.categoryService.addCategory(name, description, image);
        if (isAdded) {
            log.info("Category created successfully");
            return ResponseModel.created("Category created");
        } else {
            log.info("Category failed to create");
            return ResponseModel.error("Category creation failed");
        }
    }

    @PutMapping("update")
    ResponseEntity<?> updateCategory(@RequestParam long id,@RequestParam String name, @RequestParam String description, @RequestParam(required = false) MultipartFile image) {{
        Category category = this.categoryService.getById(id);
        if (category == null)
            return ResponseModel.error("Category not found");
        if (name == null || name.isEmpty())
            return ResponseModel.error("Category Name should not be empty");
        category.setName(name);
        category.setDescription(description);
        try {
            if (image != null) {
                category.setImage(FileUtils.compressFile(image.getBytes()));
                category.setImageType(image.getContentType());
                category.setImageName(image.getName());
            }
        } catch (IOException e) {
            return ResponseModel.error("image error");
        }
        this.categoryService.update(category);
        return ResponseModel.success("Category updated successfully");

    }}

    @PostMapping("list")
    ResponseEntity<?> getCategoryList(@RequestBody(required = false) SearchRequestModel searchRequest) {
        Page<Category> getAllCategory = this.categoryService.searchCategory(searchRequest);
        return ResponseModel.success("Category List", getAllCategory);
    }

    @PutMapping("changeStatus/{categoryId}")
    ResponseEntity<?> getCategoryList(@PathVariable long categoryId) {
        Category category = this.categoryService.getById(categoryId);
        if (category == null)
            return ResponseModel.error("Category not found");
        category.setStatus(!category.isStatus());
        this.categoryService.update(category);
        return ResponseModel.success("Category "+ (category.isStatus()? " enabled" : " Disabled"));
    }

    @GetMapping("all")
    ResponseEntity<?> getAllCategoryList(@RequestParam int start, @RequestParam int size) {
        Page<Category> getAllCategory = this.categoryService.getAll(start, size);
        List<CategoryModel> allCategoryLst = this.mapper.map(getAllCategory.getContent(), new TypeToken<List<CategoryModel>>() {
        }.getType());
        return ResponseModel.success("Category List", allCategoryLst, getAllCategory);
    }

    @GetMapping("icon/{categoryId}")
    ResponseEntity<?> getCategoryIcon(@PathVariable long categoryId) {
        Category category = this.categoryService.getById(categoryId);
        return ResponseModel.sendMedia(category.getImage(), category.getImageType());
    }

    @DeleteMapping("{categoryId}")
    ResponseEntity<?> deleteCategory(@PathVariable long categoryId) {
        this.categoryService.deleteCategory(categoryId);
        return ResponseModel.deleted();
    }
}
