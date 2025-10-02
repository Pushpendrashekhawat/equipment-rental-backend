package com.bidforsure.tools.categories.controllers;

import com.bidforsure.tools.categories.models.Category;
import com.bidforsure.tools.categories.models.Subcategory;
import com.bidforsure.tools.categories.models.SubcategoryModel;
import com.bidforsure.tools.categories.models.SubcategoryWithPriceModel;
import com.bidforsure.tools.categories.services.SubcategoryService;
import com.bidforsure.tools.utils.FileUtils;
import com.bidforsure.tools.utils.ResponseModel;
import com.bidforsure.tools.utils.SearchRequestModel;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.RoundingMode;
import java.util.ArrayList;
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

    @PutMapping("update")
    ResponseEntity<?> updateSubcategory(@RequestParam long id,@RequestParam String name, @RequestParam String description, @RequestParam long categoryId, @RequestParam(required = false) MultipartFile image) {

        if (id <1 )
            return ResponseModel.error("Id should not be empty");
        if (name == null || name.isEmpty())
            return ResponseModel.error("Name should not be empty");
        if (categoryId < 1)
            return ResponseModel.error("Id should not be empty");

        Subcategory existingSubcategory = this.subcategoryService.getById(id);
        if (existingSubcategory == null)
            return ResponseModel.error("Subcategory not found");

        existingSubcategory.setName(name);
        existingSubcategory.setDescription(description);
        existingSubcategory.setCategory(new Category(categoryId));
        try {
            if (image != null) {
                existingSubcategory.setImage(FileUtils.compressFile(image.getBytes()));
                existingSubcategory.setImageType(image.getContentType());
                existingSubcategory.setImageName(image.getName());
            }
        } catch (IOException e) {
            return ResponseModel.error("image error");
        }
        this.subcategoryService.update(existingSubcategory);
        return ResponseModel.success("Subcategory updated successfully");
    }


    @PostMapping("list")
    ResponseEntity<?> getSubcategoryList(@RequestBody(required = false) SearchRequestModel searchRequest) {
        Page<Subcategory> getAllCategory = this.subcategoryService.searchSubcategory(searchRequest);
        return ResponseModel.success("Subcategory List", getAllCategory);
    }
    @GetMapping("all")
    ResponseEntity<?> getAllSubcategoryList(@RequestParam int start, @RequestParam int size) {
        Page<Subcategory> getAllSubcategory = this.subcategoryService.getAll(start,size);
        List<SubcategoryModel> allSubcategory = this.mapper.map(getAllSubcategory.getContent(), new TypeToken<List<SubcategoryModel>>(){}.getType());
        return ResponseModel.success("Subcategory List", allSubcategory, getAllSubcategory);
    }
    @GetMapping("byCategory/all/{categoryId}")
    ResponseEntity<?> getAllSubcategoryList(@PathVariable long categoryId, @RequestParam int start, @RequestParam int size) {
        Page<Subcategory> getAllSubcategory = this.subcategoryService.getAllByCategory(categoryId, start,size);
        List<SubcategoryModel> allSubcategoryWiseSubcategory = this.mapper.map(getAllSubcategory.getContent(), new TypeToken<List<SubcategoryModel>>(){}.getType());
        return ResponseModel.success("Subcategory List", allSubcategoryWiseSubcategory, getAllSubcategory);
    }
    @PutMapping("changeStatus/{subcategoryId}")
    ResponseEntity<?> changeStatusCategoryIcon(@PathVariable long subcategoryId) {
        Subcategory subcategory = this.subcategoryService.getById(subcategoryId);
        if (subcategory == null)
            return ResponseModel.error("Category not found");
        subcategory.setStatus(!subcategory.isStatus());
        this.subcategoryService.update(subcategory);
        return ResponseModel.success("Subcategory "+ (subcategory.isStatus()? " enabled" : " Disabled"));
    }
    @GetMapping("icon/{subcategoryId}")
    ResponseEntity<?> getCategoryIcon(@PathVariable long subcategoryId) {
        Subcategory subcategory = this.subcategoryService.getById(subcategoryId);
        return ResponseModel.sendMedia(subcategory.getImage(), subcategory.getImageType());
    }

    @PostMapping("byCategory")
    ResponseEntity<?> getSubcategoryIcon(@RequestBody SearchRequestModel searchRequest) {
        Page<Subcategory> subcategoryPage = this.subcategoryService.getByCategory(searchRequest);
        List<SubcategoryWithPriceModel> subcategoriesWithPrice = new ArrayList<>();

        for (Subcategory item : subcategoryPage.getContent()) {
            SubcategoryWithPriceModel subcategoryWithPrice = new SubcategoryWithPriceModel();
            subcategoryWithPrice.setId(item.getId());
            subcategoryWithPrice.setName(item.getName());
            subcategoryWithPrice.setDescription(item.getDescription());
            subcategoryWithPrice.setImageName(item.getImageName());
            subcategoryWithPrice.setStatus(item.isStatus());
            subcategoryWithPrice.setCategory(item.getCategory());

            // Calculate minimum price for this subcategory
            Integer minPrice = this.subcategoryService.getMinimumPriceForSubcategory(item.getId());
            subcategoryWithPrice.setPriceStartsFrom(roundToSignificant(minPrice));

            subcategoriesWithPrice.add(subcategoryWithPrice);
        }

        return ResponseModel.success("Subcategory by category with prices", subcategoriesWithPrice);
    }

    @DeleteMapping("{subcategoryId}")
    ResponseEntity<?> deleteCategory(@PathVariable long subcategoryId) {
        this.subcategoryService.deleteCategory(subcategoryId);
        return ResponseModel.deleted();
    }

    public static int roundToSignificant(int number) {
        if (number == 0) return 0;

        int power = (int) Math.floor(Math.log10(number));
        int factor = (int) Math.pow(10, power);

        return Math.round((float) number / factor) * factor;
    }


}
