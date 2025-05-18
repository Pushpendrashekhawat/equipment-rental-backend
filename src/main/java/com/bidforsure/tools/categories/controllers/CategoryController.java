package com.bidforsure.tools.categories.controllers;

import com.bidforsure.tools.categories.models.Category;
import com.bidforsure.tools.categories.models.CategoryModel;
import com.bidforsure.tools.categories.services.CategoryService;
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

    @PostMapping("list")
    ResponseEntity<?> getCategoryList(@RequestBody(required = false) SearchRequestModel searchRequest) {
        Page<Category> getAllCategory = this.categoryService.searchCategory(searchRequest);
        return ResponseModel.success("Category List", getAllCategory);
    }

    @GetMapping("all")
    ResponseEntity<?> getAllCategoryList(@RequestParam int start, @RequestParam int size) {
        Page<Category> getAllCategory = this.categoryService.getAll(start, size);
        Page<CategoryModel> allCategoryLst = this.mapper.map(getAllCategory, new TypeToken<Page<CategoryModel>>() {
        }.getType());
        return ResponseModel.success("Category List", allCategoryLst);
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
