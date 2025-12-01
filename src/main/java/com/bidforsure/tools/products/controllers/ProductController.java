package com.bidforsure.tools.products.controllers;

import com.bidforsure.tools.categories.models.Category;
import com.bidforsure.tools.categories.models.Subcategory;
import com.bidforsure.tools.enums.ProductsImageType;
import com.bidforsure.tools.products.models.Product;
import com.bidforsure.tools.products.models.ProductImages;
import com.bidforsure.tools.products.models.ProductPrice;
import com.bidforsure.tools.products.models.ProductResponseModel;
import com.bidforsure.tools.products.services.ProductServices;
import com.bidforsure.tools.utils.FileUtils;
import com.bidforsure.tools.utils.ResponseModel;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

@CrossOrigin
@RestController
@RequestMapping("product")
@AllArgsConstructor
public class ProductController {
    private ProductServices productServices;
    private ModelMapper mapper;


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
                                        @RequestParam String additionalDescription,
                                        @RequestParam String prices,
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
            primaryImage.setProduct(product);
            productImages.add(primaryImage);

            for (MultipartFile item : othersImg) {
                ProductImages secondaryImage = new ProductImages();
                secondaryImage.setProductsImageType(ProductsImageType.SECONDARY);
                secondaryImage.setImageName(item.getOriginalFilename());
                secondaryImage.setImageContentType(item.getContentType());
                secondaryImage.setImage(FileUtils.compressFile(item.getBytes()));
                secondaryImage.setProduct(product);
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
            categories.forEach((val) -> categoryList.add(new Category(val)));
            product.setCategories(categoryList);

            List<Subcategory> subcategoyList = new ArrayList<>();
            subcategories.forEach((val) -> subcategoyList.add(new Subcategory(val)));
            product.setSubcategories(subcategoyList);
            // ---- ProductCategoryMap--------------

            // ------- Prices -------------
            ObjectMapper mapper = new ObjectMapper();
            List<ProductPrice> pricesList = mapper.readValue(prices, new TypeReference<>() {
            });
            product.setPrices(pricesList);
            pricesList.forEach((ProductPrice item) -> item.setProduct(product));

            this.productServices.saveProduct(product);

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

        if (product == null)
            return ResponseModel.error("Product not found");
        if (product.getAdditionalDescription()==null || product.getAdditionalDescription().isEmpty()){
            String rawValue = "{}";
            product.setAdditionalDescription(rawValue);
        }
        return ResponseModel.success("Product", product);
    }

     @GetMapping("all")
    ResponseEntity<?> getProduct(@RequestParam int start, @RequestParam int size) {
        Page<Product> allProduct = this.productServices.getAllProducts(start,size);
         if (allProduct == null)
             return ResponseModel.error("Products not found");
        List<ProductResponseModel> products = mapper.map(allProduct.getContent(), new TypeToken<List<ProductResponseModel>>(){}.getType());

        return ResponseModel.success("Product", products,allProduct );
    }



    /**
     * Get Product image
     *
     * @param productImageId product image id given as primaryImage or secondaryImage List
     * @return Image
     */
    @GetMapping("otherImage/{productImageId}")
    ResponseEntity<?> getProductImage(@PathVariable long productImageId) {
        ProductImages productImages = this.productServices.getProductImageById(productImageId);
        if (productImages == null)
            return ResponseModel.error("Image not found");
        return ResponseModel.sendMedia(productImages.getImage(), productImages.getImageContentType());
    }

    @GetMapping("mainImage/{productId}")
    ResponseEntity<?> getProductMainImage(@PathVariable long productId) {
        ProductImages productImages = this.productServices.getProductImageByProductIdAndType(productId, ProductsImageType.MAIN);
        return ResponseModel.sendMedia(productImages.getImage(), productImages.getImageContentType());
    }

    @PutMapping("replaceMainImage")
    ResponseEntity<?> updateProductMainImage(@RequestParam MultipartFile image, @RequestParam long id) throws IOException {
        ProductImages productImages = this.productServices.getProductImageByProductIdAndType(id, ProductsImageType.MAIN);
        if (productImages == null)
            return ResponseModel.error("Image not found");
        productImages.setImageName(image.getOriginalFilename());
        productImages.setImageContentType(image.getContentType());
        productImages.setImage(FileUtils.compressFile(image.getBytes()));
        this.productServices.saveUpdateProductsImages(productImages);
        return ResponseModel.deleted();
    }

    @PutMapping("addProductOthersImage")
    ResponseEntity<?> addProductOthersImage(@RequestParam MultipartFile image, @RequestParam long projectId) throws IOException {
        ProductImages productImages = new ProductImages();
        productImages.setProductsImageType(ProductsImageType.SECONDARY);
        productImages.setImageName(image.getOriginalFilename());
        productImages.setImageContentType(image.getContentType());
        productImages.setImage(FileUtils.compressFile(image.getBytes()));
        productImages.setProduct(new Product(projectId));
        this.productServices.saveUpdateProductsImages(productImages);
        return ResponseModel.deleted();
    }

    @DeleteMapping("productImage/{productImageId}")
    ResponseEntity<?> deleteProductImage(@PathVariable long productImageId) {
        ProductImages productImages = this.productServices.getProductImageById(productImageId);
        if (productImages == null)
            return ResponseModel.error("Image not found");
        if (productImages.getProductsImageType().equals(ProductsImageType.MAIN))
            return ResponseModel.error("Product Main image should not be delete, Its only replace");
        this.productServices.deleteProductImage(productImageId);
        return ResponseModel.deleted();
    }

    @GetMapping("category/{categoryId}")
    ResponseEntity<?> getProductsListByCategoryId(@PathVariable long categoryId, @RequestParam int start, @RequestParam int size) {
        Page<Product> productList = this.productServices.findAllByCategory(categoryId, start, size);
        if (productList == null)
            return ResponseModel.error("Products not found");
        List<ProductResponseModel> products = mapper.map(productList.getContent(), new TypeToken<List<ProductResponseModel>>(){}.getType());
        return ResponseModel.success("Categories products",products, productList);
    }

    @GetMapping("subcategory/{subcategoryId}")
    ResponseEntity<?> getProductsListBySubcategoryId(@PathVariable long subcategoryId, @RequestParam int start, @RequestParam int size) {
        Page<Product> productList = this.productServices.findAllBySubcategory(subcategoryId, start, size);
        if (productList == null)
            return ResponseModel.error("Products not found");
        List<ProductResponseModel> products = mapper.map(productList.getContent(), new TypeToken<List<ProductResponseModel>>(){}.getType());
        return ResponseModel.success("Categories products",products, productList);
    }

    @DeleteMapping("{productId}")
    ResponseEntity<?> deleteProduct(@PathVariable long productId) {
        Product product = this.productServices.getById(productId);

        if (product == null)
            return ResponseModel.error("Product not found");
        this.productServices.deleteProductById(productId);
        return ResponseModel.deleted();
    }

    /**
     * Update product details including name, description, prices, categories, and subcategories
     * This endpoint updates all product information except images (images are handled separately)
     *
     * @param productId - ID of the product to update
     * @param name - updated product name (required)
     * @param description - updated product description (required)
     * @param shortDescription - updated short description for listing view (required)
     * @param additionalDescription - updated additional description/specifications in JSON format (optional)
     * @param prices - prices JSON array with smart merge logic:
     *                 - If productPriceId is provided (>0): Updates existing price entry
     *                 - If productPriceId is not provided/0: Adds new price entry
     *                 - Price entries not included in request are kept unchanged
     *                 Each price entry contains:
     *                   - productPriceId (optional, for updating existing)
     *                   - amount (Base Amount)
     *                   - amountDaily (Daily Amount)
     *                   - amountWeekly (Weekly Amount)
     *                   - amountMonthly (Monthly Amount)
     *                   - city (object with id field)
     *                 Example for UPDATE: [{"productPriceId":1,"amount":8000,"amountDaily":8000,"amountWeekly":40000,"amountMonthly":130000,"city":{"id":1}}]
     *                 Example for ADD NEW: [{"amount":7917,"amountDaily":7917,"amountWeekly":39583,"amountMonthly":126667,"city":{"id":2}}]
     * @param categories - updated category IDs (can be multiple)
     * @param subcategories - updated subcategory IDs (can be multiple)
     * @return status 200 OK with success message or error message
     */
    @PutMapping("update/{productId}")
    public ResponseEntity<?> updateProduct(@PathVariable long productId,
                                          @RequestParam String name,
                                          @RequestParam String description,
                                          @RequestParam String shortDescription,
                                          @RequestParam(required = false, defaultValue = "{}") String additionalDescription,
                                          @RequestParam String prices,
                                          @RequestParam Set<Long> categories,
                                          @RequestParam Set<Long> subcategories) {
        try {
            // Validate required fields
            if (name == null || name.trim().isEmpty()) {
                return ResponseModel.error("Product name is required");
            }
            if (categories == null || categories.isEmpty()) {
                return ResponseModel.error("At least one category is required");
            }
            if (subcategories == null || subcategories.isEmpty()) {
                return ResponseModel.error("At least one subcategory is required");
            }

            // Check if product exists
            Product existingProduct = this.productServices.getById(productId);
            if (existingProduct == null) {
                return ResponseModel.error("Product not found");
            }

            // Create product object with updated values
            Product product = new Product();
            product.setId(productId);
            product.setName(name.trim());
            product.setDescription(description.trim());
            product.setShortDescription(shortDescription.trim());
            product.setAdditionalDescription(additionalDescription);

            // Update categories
            List<Category> categoryList = new ArrayList<>();
            categories.forEach((val) -> categoryList.add(new Category(val)));
            product.setCategories(categoryList);

            // Update subcategories
            List<Subcategory> subcategoryList = new ArrayList<>();
            subcategories.forEach((val) -> subcategoryList.add(new Subcategory(val)));
            product.setSubcategories(subcategoryList);

            // Parse and validate prices
            ObjectMapper mapper = new ObjectMapper();
            List<ProductPrice> pricesList = mapper.readValue(prices, new TypeReference<>() {});
            
            if (pricesList == null || pricesList.isEmpty()) {
                return ResponseModel.error("At least one price entry is required");
            }

            product.setPrices(pricesList);

            // Update the product
            this.productServices.updateProduct(product);

            return ResponseModel.success("Product updated successfully");
        } catch (Exception e) {
            return ResponseModel.error("Error updating product: " + e.getMessage());
        }
    }

}

