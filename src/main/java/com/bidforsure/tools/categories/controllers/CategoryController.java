package com.bidforsure.tools.categories.controllers;

import com.bidforsure.tools.categories.models.Category;
import com.bidforsure.tools.categories.services.CategoryService;
import com.bidforsure.tools.utils.ResponseModel;
import com.bidforsure.tools.utils.SearchRequestModel;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

    @PostMapping
    ResponseEntity<?> createCategory(@RequestParam String categoryName, @RequestParam String categoryDesc, @RequestParam MultipartFile icon) {
        if (categoryName == null || categoryName.isEmpty())
            return ResponseModel.error("Category Name should not be empty");

        Category existingCategory = this.categoryService.getByName(categoryName.trim());
        if (existingCategory != null)
            return ResponseModel.error("Category Name already existed");
        boolean isAdded = this.categoryService.addCategory(categoryName, categoryDesc, icon);
        if (isAdded)
            return ResponseModel.created("Category created");
        else
            return ResponseModel.error("Category not added");
    }

    @PostMapping("list")
    ResponseEntity<?> getCategoryList(@RequestBody(required = false) SearchRequestModel searchRequest) {
        Page<Category> getAllCategory = this.categoryService.searchCategory(searchRequest);
        return ResponseModel.success("Category List", getAllCategory);
    }

    @GetMapping("icon/{categoryId}")
    ResponseEntity<?> getCategoryIcon(@PathVariable long categoryId) {
        Category category = this.categoryService.getById(categoryId);
        return ResponseModel.sendMedia(category.getFile(), category.getFileType());
    }

    @DeleteMapping("{categoryId}")
    ResponseEntity<?> deleteCategory(@PathVariable long categoryId) {
        this.categoryService.deleteCategory(categoryId);
        return ResponseModel.deleted();
    }

}
