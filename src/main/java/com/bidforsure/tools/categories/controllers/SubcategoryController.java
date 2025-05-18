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
    ResponseEntity<?> createSubcategory(@RequestParam String name, @RequestParam String description, @RequestParam long categoryId, @RequestParam MultipartFile image) {
        if (name == null || name.isEmpty())
            return ResponseModel.error("Name should not be empty");
        if (categoryId < 1)
            return ResponseModel.error("Id should not be empty");

        Subcategory existingSubcategory = this.subcategoryService.getByName(name);
        if (existingSubcategory != null)
            return ResponseModel.error("Subcategory Name already existed");
        boolean isAdded = this.subcategoryService.addUpdate(name, description, categoryId, image);
        if (isAdded)
            return ResponseModel.created("Subcategory created");
        else
            return ResponseModel.error("Subcategory not added");
    }

    @PostMapping("list")
    ResponseEntity<?> getSubcategoryList(@RequestBody(required = false) SearchRequestModel searchRequest) {
        Page<Subcategory> getAllCategory = this.subcategoryService.searchSubcategory(searchRequest);
        return ResponseModel.success("Subcategory List", getAllCategory);
    }
    @GetMapping("all")
    ResponseEntity<?> getAllSubcategoryList(@RequestParam int start, @RequestParam int size) {
        Page<Subcategory> getAllCategory = this.subcategoryService.getAll(start,size);
        Page<SubcategoryModel> allCategory = this.mapper.map(getAllCategory, new TypeToken<Page<SubcategoryModel>>(){}.getType());
        return ResponseModel.success("Subcategory List", allCategory);
    }
    @GetMapping("byCategory/all/{categoryId}")
    ResponseEntity<?> getAllSubcategoryList(@PathVariable long categoryId, @RequestParam int start, @RequestParam int size) {
        Page<Subcategory> getAllCategory = this.subcategoryService.getAllByCategory(categoryId, start,size);
        Page<SubcategoryModel> allCategoryWiseSubcategory = this.mapper.map(getAllCategory, new TypeToken<Page<SubcategoryModel>>(){}.getType());
        return ResponseModel.success("Subcategory List", allCategoryWiseSubcategory);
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
