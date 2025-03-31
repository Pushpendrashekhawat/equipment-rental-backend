package com.bidforsure.tools.products.controllers;

import com.bidforsure.tools.categories.models.Category;
import com.bidforsure.tools.categories.models.Subcategory;
import com.bidforsure.tools.products.models.*;
import com.bidforsure.tools.products.services.ProductServices;
import com.bidforsure.tools.settings.models.City;
import com.bidforsure.tools.utils.ResponseModel;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@CrossOrigin
@RestController
@RequestMapping("product")
@AllArgsConstructor
public class ProductController {
    private ProductServices productServices;


    @PostMapping("add")
    public ResponseEntity<?> addProduct(@RequestParam String productDetails, @RequestParam MultipartFile image) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            AddProductModel addProductModel = objectMapper.readValue(productDetails, new TypeReference<AddProductModel>() {
            });
            List<AddProductModel> addProductModels = new ArrayList<>();
            addProductModels.add(addProductModel);


            // -----------product details
            Product product = new Product();
            product.setName(addProductModel.getName());
            product.setDescription(addProductModel.getDescription());
            product.setShortDescription(addProductModel.getShortDescription());
            product.setAdditionalDescription(addProductModel.getAdditionalDescription());
            //------------productImage
            ProductImages productImages = new ProductImages();
            productImages.setImageName("Na");


            // -------------Variant
            List<Variants> variantsList = new ArrayList<>();
            for (AddProductModel.VariantData item : addProductModel.getVariants()) {
                Variants newVariant = new Variants();
                newVariant.setName(item.getName());
                newVariant.setDescription(item.getDescription());
                newVariant.setShortDescription(item.getShortDescription());
                newVariant.setAdditionalSpecs(item.getAdditionalSpecs());
                newVariant.setGeneralPrice(item.getGeneralPrice());
                List<ProductPrice> productPriceList = new ArrayList<>();
                for (AddProductModel.VariantData.PriceList priceItem : item.getPriceList()) {
                    ProductPrice productPrice = new ProductPrice();
                    productPrice.setCity(new City(priceItem.getCityId()));
                    productPrice.setAmountDaily(priceItem.getAmountDaily());
                    productPrice.setAmountWeekly(priceItem.getAmountWeekly());
                    productPrice.setAmountMonthly(priceItem.getAmountMonthly());
                    productPrice.setVariant(newVariant);
                    productPriceList.add(productPrice);
                }
                newVariant.setPrices(productPriceList);
                newVariant.setProduct(product);
                variantsList.add(newVariant);
            }
            product.setVariants(variantsList);


            List<Category> categories = new ArrayList<>();
            addProductModel.getCategories().forEach((val) -> {
                categories.add(new Category(val));
            });
            product.setCategories(categories);

            List<Subcategory> subcategories = new ArrayList<>();
            addProductModel.getSubcategories().forEach((val) -> {
                subcategories.add(new Subcategory(val));
            });
            product.setSubcategories(subcategories);


            this.productServices.saveProduct(product);


            return ResponseModel.success("Product added successfully", addProductModels);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @GetMapping("{productId}")
    ResponseEntity<?> getProduct(@PathVariable long productId) {
        Product product = this.productServices.getById(productId);
        return ResponseModel.success("Product", product);
    }
}

