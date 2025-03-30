package com.bidforsure.tools.categories.controllers;

import com.bidforsure.tools.categories.models.Subcategory;
import com.bidforsure.tools.categories.models.SubcategoryModel;
import com.bidforsure.tools.categories.services.SubcategoryService;
import com.bidforsure.tools.utils.ResponseModel;
import com.bidforsure.tools.utils.SearchRequestModel;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("subcategory")
@AllArgsConstructor
public class SubcategoryController {
    private SubcategoryService subcategoryService;
    private ModelMapper mapper;

    @PostMapping("add")
    ResponseEntity<?> createSubcategory(@RequestParam String subcategoryName, @RequestParam String subcategoryDesc, @RequestParam long categoryId, @RequestParam MultipartFile icon) {
        if (subcategoryName == null || subcategoryName.isEmpty())
            return ResponseModel.error("Category Name should not be empty");
        if (categoryId < 1)
            return ResponseModel.error("CategoryId should not be empty");

        Subcategory existingSubcategory = this.subcategoryService.getByName(subcategoryName);
        if (existingSubcategory != null)
            return ResponseModel.error("Subcategory Name already existed");
        boolean isAdded = this.subcategoryService.addUpdate(subcategoryName, subcategoryDesc, categoryId, icon);
        if (isAdded)
            return ResponseModel.created("Category created");
        else
            return ResponseModel.error("Category not added");
    }

    @PostMapping("list")
    ResponseEntity<?> getSubcategoryList(@RequestBody(required = false) SearchRequestModel searchRequest) {
        Page<Subcategory> getAllCategory = this.subcategoryService.searchSubcategory(searchRequest);
        return ResponseModel.success("Subcategory List", getAllCategory);
    }
    @GetMapping("all")
    ResponseEntity<?> getAllSubcategoryList() {
        List<Subcategory> getAllCategory = this.subcategoryService.getAll();
        List<SubcategoryModel> allCategory = this.mapper.map(getAllCategory, new TypeToken<List<SubcategoryModel>>(){}.getType());
        return ResponseModel.success("Subcategory List", allCategory);
    }
    @GetMapping("byCategory/all/{categoryId}")
    ResponseEntity<?> getAllSubcategoryList(@PathVariable long categoryId) {
        List<Subcategory> getAllCategory = this.subcategoryService.getAllByCategory(categoryId);
        List<SubcategoryModel> allCategory = this.mapper.map(getAllCategory, new TypeToken<List<SubcategoryModel>>(){}.getType());
        return ResponseModel.success("Subcategory List", allCategory);
    }

    @GetMapping("icon/{subcategoryId}")
    ResponseEntity<?> getCategoryIcon(@PathVariable long subcategoryId) {
        Subcategory subcategory = this.subcategoryService.getById(subcategoryId);
        return ResponseModel.sendMedia(subcategory.getImage(), subcategory.getImageType());
    }

    @PostMapping("byCategory")
    ResponseEntity<?> getSubcategoryIcon(@RequestBody SearchRequestModel searchRequest) {
        Page<Subcategory> subcategory = this.subcategoryService.getByCategory(searchRequest);
        return ResponseModel.success("Subcategory by category", subcategory);
    }
}
