package com.bidforsure.tools.products.controllers;

import com.bidforsure.tools.categories.models.Category;
import com.bidforsure.tools.categories.models.Subcategory;
import com.bidforsure.tools.enums.ProductsImageType;
import com.bidforsure.tools.products.models.Product;
import com.bidforsure.tools.products.models.ProductImages;
import com.bidforsure.tools.products.models.ProductPrice;
import com.bidforsure.tools.products.services.ProductServices;
import com.bidforsure.tools.utils.FileUtils;
import com.bidforsure.tools.utils.ResponseModel;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@CrossOrigin
@RestController
@RequestMapping("product")
@AllArgsConstructor
public class ProductController {
    private ProductServices productServices;


    /**
     * Add product all details in one with images
     *
     * @param primaryImg - product Primary Image
     * @param othersImg  - list of product secondary images
     * @return status doe 201 as created
     */
    @PostMapping("add")
    public ResponseEntity<?> addProduct(@RequestParam String name,
                                        @RequestParam String description,
                                        @RequestParam String shortDescription,
                                        @RequestParam Map<String, String> additionalDescription,
                                        @RequestParam List<ProductPrice> prices,
                                        @RequestParam Set<Long> categories,
                                        @RequestParam Set<Long> subcategories,
                                        @RequestParam MultipartFile primaryImg,
                                        @RequestParam MultipartFile[] othersImg) {
        try {
            Product product = new Product();
            //------------productImage
            List<ProductImages> productImages = new ArrayList<>();
            // -- PrimaryImage ----
            ProductImages primaryImage = new ProductImages();
            primaryImage.setProductsImageType(ProductsImageType.MAIN);
            primaryImage.setImageName(primaryImg.getOriginalFilename());
            primaryImage.setImageContentType(primaryImg.getContentType());
            primaryImage.setImage(FileUtils.compressFile(primaryImg.getBytes()));
            productImages.add(primaryImage);

            for (MultipartFile item : othersImg) {
                ProductImages secondaryImage = new ProductImages();
                secondaryImage.setProductsImageType(ProductsImageType.SECONDARY);
                secondaryImage.setImageName(item.getOriginalFilename());
                secondaryImage.setImageContentType(item.getContentType());
                secondaryImage.setImage(FileUtils.compressFile(item.getBytes()));
                productImages.add(secondaryImage);
            }
            // -----------product details
            product.setName(name);
            product.setDescription(description);
            product.setShortDescription(shortDescription);
            product.setAdditionalDescription(additionalDescription);
            product.setImages(productImages);

            // ---- ProductCategoryMap--------------
            List<Category> categoryList = new ArrayList<>();
            categories.forEach((val) -> {
                categoryList.add(new Category(val));
            });
            product.setCategories(categoryList);

            List<Subcategory> subcategoyList = new ArrayList<>();
            subcategories.forEach((val) -> {
                subcategoyList.add(new Subcategory(val));
            });
            product.setSubcategories(subcategoyList);
            // ---- ProductCategoryMap--------------

            // ------- Prices -------------
            product.setPrices(prices);
            Product savedProduct = this.productServices.saveProduct(product);

            return ResponseModel.created("Product added successfully");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Get product details by productId
     *
     * @param productId - product Id
     * @return product details with 200Ok status
     */
    @GetMapping("{productId}")
    ResponseEntity<?> getProduct(@PathVariable long productId) {
        Product product = this.productServices.getById(productId);
        return ResponseModel.success("Product", product);
    }

    /**
     * Get Product image
     *
     * @param imageId product image Id given as primaryImage or secondaryImage List
     * @return Image
     */
    @GetMapping("productImage/{imageId}")
    ResponseEntity<?> getProductImage(@PathVariable long imageId) {
        ProductImages productImages = this.productServices.getProductImageById(imageId);
        return ResponseModel.sendMedia(productImages.getImage(), productImages.getImageContentType());
    }

    @DeleteMapping("productImage/{imageId}")
    ResponseEntity<?> deleteProductImage(@PathVariable long imageId) {
        Product existingProduct = this.productServices.getById(imageId);
        if (existingProduct != null) {
            return ResponseModel.error("product not found");
        }
        this.productServices.deleteProductImage(imageId);
        return ResponseModel.deleted();
    }

    @GetMapping("category/{categoryId}")
    ResponseEntity<?> getProductsListByCategoryId(@PathVariable long categoryId, @RequestParam int start, @RequestParam int size) {
        Page<Product> productList = this.productServices.findAllByCategory(categoryId, start, size);
        return ResponseModel.success("Categories products", productList);
    }

    @GetMapping("subcategory/{subcategoryId}")
    ResponseEntity<?> getProductsListBySubcategoryId(@PathVariable long subcategoryId, @RequestParam int start, @RequestParam int size) {
        Page<Product> productList = this.productServices.findAllBySubcategory(subcategoryId, start, size);
        return ResponseModel.success("subcategories products", productList);
    }

}

