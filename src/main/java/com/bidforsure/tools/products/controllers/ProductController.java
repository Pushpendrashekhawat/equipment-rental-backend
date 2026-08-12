package com.bidforsure.tools.products.controllers;

import com.bidforsure.tools.categories.models.Category;
import com.bidforsure.tools.categories.models.Subcategory;
import com.bidforsure.tools.enums.ProductsImageType;
import com.bidforsure.tools.products.models.*;
import com.bidforsure.tools.products.services.ProductServices;
import com.bidforsure.tools.utils.FileUtils;
import com.bidforsure.tools.utils.ResponseModel;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@CrossOrigin
@RestController
@RequestMapping("product")
@AllArgsConstructor
@Slf4j
public class ProductController {
    private ProductServices productServices;
    private ModelMapper mapper;

    /**
     * Convert Product entity to ProductResponseModel with category and subcategory IDs
     */
    private ProductResponseModel convertToProductResponseModel(Product product) {
        ProductResponseModel responseModel = new ProductResponseModel();
        responseModel.setId(product.getId());
        responseModel.setName(product.getName());
        responseModel.setDescription(product.getDescription());
        responseModel.setShortDescription(product.getShortDescription());
        responseModel.setEnquiry(product.isEnquiry());
        responseModel.setMinCapacity(product.getMinCapacity());
        responseModel.setMaxCapacity(product.getMaxCapacity());
        responseModel.setCapacityUnit(product.getCapacityUnit());

        if (product.getCategories() != null) {
            responseModel.setCategoryId(product.getCategories().stream()
                .map(c -> String.valueOf(c.getId()))
                .collect(Collectors.joining(",")));
        }
        if (product.getSubcategories() != null) {
            responseModel.setSubcategoryId(product.getSubcategories().stream()
                .map(s -> String.valueOf(s.getId()))
                .collect(Collectors.joining(",")));
        }

        if (product.getPrices() != null && !product.getPrices().isEmpty()) {
            Integer minPrice = product.getPrices().stream()
                .mapToInt(ProductPrice::getAmountDaily)
                .min()
                .orElse(0);
            responseModel.setPriceStartFrom(minPrice);
        }

        return responseModel;
    }
    /**
     * Add product all details in one with images.
     * Multipart field names match {@link ProductWriteRequest} (admin FE FormData contract).
     */
    @PostMapping(value = "/add", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> addProduct(@Valid @ModelAttribute ProductWriteRequest request) {
        try {
            ResponseEntity<?> validationError = validateWriteRequest(request);
            if (validationError != null) {
                return validationError;
            }
            Product product = new Product();
            applyWriteRequestFields(product, request);
            if (!request.isEnquiry() && (request.getPrices() == null || request.getPrices().isBlank())) {
                return ResponseModel.error("Prices are required for rental products");
            }
            List<ProductImages> productImages = new ArrayList<>();
            if (request.getPrimaryImg() != null && !request.getPrimaryImg().isEmpty()) {
                ProductImages mainImg = new ProductImages();
                mainImg.setProductsImageType(ProductsImageType.MAIN);
                mainImg.setImageName(request.getPrimaryImg().getOriginalFilename());
                mainImg.setImageContentType(request.getPrimaryImg().getContentType());
                mainImg.setImage(FileUtils.compressFile(request.getPrimaryImg().getBytes()));
                mainImg.setProduct(product);
                productImages.add(mainImg);
            }
            if (request.getOthersImg() != null) {
                for (MultipartFile item : request.getOthersImg()) {
                    ProductImages secImg = new ProductImages();
                    secImg.setProductsImageType(ProductsImageType.SECONDARY);
                    secImg.setImageName(item.getOriginalFilename());
                    secImg.setImageContentType(item.getContentType());
                    secImg.setImage(FileUtils.compressFile(item.getBytes()));
                    secImg.setProduct(product);
                    productImages.add(secImg);
                }
            }
            product.setImages(productImages);
            ObjectMapper mapper = new ObjectMapper();
            if (!request.isEnquiry()) {
                List<ProductPrice> pricesList = mapper.readValue(request.getPrices(), new TypeReference<List<ProductPrice>>() {});
                pricesList.forEach(item -> item.setProduct(product));
                product.setPrices(pricesList);
            } else {
                product.setPrices(Collections.emptyList());
            }
            this.productServices.saveProduct(product);
            return ResponseModel.created("Product added successfully");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error adding product: " + e.getMessage());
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

        if (product == null) return ResponseModel.error("Product not found");
        if (product.getAdditionalDescription() == null || product.getAdditionalDescription().isEmpty()) {
            String rawValue = "{}";
            product.setAdditionalDescription(rawValue);
        }
        return ResponseModel.success("Product", product);
    }

    @GetMapping("all")
    ResponseEntity<?> getProduct(@RequestParam int start, @RequestParam int size) {
        Page<Product> allProduct = this.productServices.getAllProducts(start, size);
        if (allProduct == null) return ResponseModel.error("Products not found");
        List<ProductResponseModel> products = mapper.map(allProduct.getContent(), new TypeToken<List<ProductResponseModel>>() {
        }.getType());
        return ResponseModel.success("Product", products, allProduct);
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
        if (productImages == null) return ResponseModel.error("Image not found");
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
        if (productImages == null) return ResponseModel.error("Image not found");
        productImages.setImageName(image.getOriginalFilename());
        productImages.setImageContentType(image.getContentType());
        productImages.setImage(FileUtils.compressFile(image.getBytes()));
        this.productServices.saveUpdateProductsImages(productImages);
        return ResponseModel.deleted();
    }

    @PutMapping("addProductOthersImage")
    ResponseEntity<?> addProductOthersImage(@RequestParam MultipartFile image, @RequestParam long productId) throws IOException {
        ProductImages productImages = new ProductImages();
        productImages.setProductsImageType(ProductsImageType.SECONDARY);
        productImages.setImageName(image.getOriginalFilename());
        productImages.setImageContentType(image.getContentType());
        productImages.setImage(FileUtils.compressFile(image.getBytes()));
        productImages.setProduct(new Product(productId));
        this.productServices.saveUpdateProductsImages(productImages);
        return ResponseModel.deleted();
    }

    @DeleteMapping("productImage/{productImageId}")
    ResponseEntity<?> deleteProductImage(@PathVariable long productImageId) {
        ProductImages productImages = this.productServices.getProductImageById(productImageId);
        if (productImages == null) return ResponseModel.error("Image not found");
        if (productImages.getProductsImageType().equals(ProductsImageType.MAIN))
            return ResponseModel.error("Product Main image should not be delete, Its only replace");
        this.productServices.deleteProductImage(productImageId);
        return ResponseModel.deleted();
    }

    @GetMapping("category/{categoryId}")
    ResponseEntity<?> getProductsListByCategoryId(@PathVariable long categoryId, @RequestParam int start, @RequestParam int size) {
        Page<Product> productList = this.productServices.findAllByCategory(categoryId, start, size);
        if (productList == null) return ResponseModel.error("Products not found");
        List<ProductResponseModel> products = productList.getContent().stream().map(this::convertToProductResponseModel).toList();
        return ResponseModel.success("Categories products", products, productList);
    }

    @GetMapping("subcategory/{subcategoryId}")
    ResponseEntity<?> getProductsListBySubcategoryId(@PathVariable long subcategoryId, @RequestParam int start, @RequestParam int size) {
        Page<Product> productList = this.productServices.findAllBySubcategory(subcategoryId, start, size);
        if (productList == null) return ResponseModel.error("Products not found");

        List<ProductResponseModel> response = productList.stream()
            .map(this::convertToProductResponseModel)
            .collect(Collectors.toList());

        return ResponseModel.success("Categories products", response, productList);
    }

    @DeleteMapping("{productId}")
    ResponseEntity<?> deleteProduct(@PathVariable long productId) {
        Product product = this.productServices.getById(productId);

        if (product == null) return ResponseModel.error("Product not found");
        boolean isDeleted = this.productServices.deleteProductById(productId);
        return ResponseModel.deleted();
    }

    /**
     * Update product details (images handled by dedicated endpoints).
     * Same multipart field contract as {@code POST /product/add} via {@link ProductWriteRequest}.
     */
    @PutMapping(value = "update/{productId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateProduct(@PathVariable long productId,
                                           @Valid @ModelAttribute ProductWriteRequest request) {
        try {
            ResponseEntity<?> validationError = validateWriteRequest(request);
            if (validationError != null) {
                return validationError;
            }
            Product existingProduct = this.productServices.getById(productId);
            if (existingProduct == null) {
                return ResponseModel.error("Product not found");
            }
            Product product = new Product();
            product.setId(productId);
            applyWriteRequestFields(product, request);

            ObjectMapper mapper = new ObjectMapper();
            List<ProductPrice> pricesList = mapper.readValue(
                request.getPrices() != null ? request.getPrices() : "[]",
                new TypeReference<>() {});
            if (pricesList == null || pricesList.isEmpty()) {
                return ResponseModel.error("At least one price entry is required");
            }
            product.setPrices(pricesList);
            this.productServices.updateProduct(product);

            return ResponseModel.success("Product updated successfully");
        } catch (Exception e) {
            return ResponseModel.error("Error updating product: " + e.getMessage());
        }
    }

    private ResponseEntity<?> validateWriteRequest(ProductWriteRequest request) {
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            return ResponseModel.error("Product name is required");
        }
        if (request.getCategories() == null || request.getCategories().isEmpty()) {
            return ResponseModel.error("At least one category is required");
        }
        if (request.getSubcategories() == null || request.getSubcategories().isEmpty()) {
            return ResponseModel.error("At least one subcategory is required");
        }
        Optional<String> capacityError = request.validateCapacityBand();
        if (capacityError.isPresent()) {
            return ResponseModel.error(capacityError.get());
        }
        return null;
    }

    private void applyWriteRequestFields(Product product, ProductWriteRequest request) {
        product.setName(request.getName().trim());
        product.setDescription(request.getDescription() != null ? request.getDescription().trim() : null);
        product.setShortDescription(request.getShortDescription() != null ? request.getShortDescription().trim() : null);
        product.setAdditionalDescription(request.getAdditionalDescription());
        product.setEnquiry(request.isEnquiry());
        product.setMinCapacity(request.getMinCapacity());
        product.setMaxCapacity(request.getMaxCapacity());
        product.setCapacityUnit(request.resolveCapacityUnitOrNull());

        List<Category> categoryList = new ArrayList<>();
        if (request.getCategories() != null) {
            request.getCategories().forEach(id -> categoryList.add(new Category(id)));
        }
        product.setCategories(categoryList);

        List<Subcategory> subcategoryList = new ArrayList<>();
        if (request.getSubcategories() != null) {
            request.getSubcategories().forEach(id -> subcategoryList.add(new Subcategory(id)));
        }
        product.setSubcategories(subcategoryList);
    }

    /**
     * Search products by name
     *
     * @param keyword - search keyword to find products by name (case-insensitive, contains match)
     * @param start   - page number (default 0)
     * @param size    - page size (default 10, max 500)
     * @return paginated list of products matching the search criteria
     */
    @GetMapping("search")
    ResponseEntity<?> searchProducts(@RequestParam String keyword, @RequestParam(defaultValue = "0") int start, @RequestParam(defaultValue = "10") int size) {
        try {
            // Validate search keyword
            if (keyword == null || keyword.trim().isEmpty()) {
                return ResponseModel.error("Search keyword is required");
            }
            // Validate pagination parameters
            if (start < 0) {
                start = 0;
            }
            if (size < 1 || size > 500) {
                size = 10;
            }
            // Search products by name
            Page<Product> searchResults = this.productServices.searchProducts(keyword.trim(), start, size);
            if (searchResults == null || searchResults.getContent().isEmpty()) {
                return ResponseModel.error("No products found matching '" + keyword + "'");
            }
            List<ProductResponseModel> products = searchResults.getContent().stream().map(product -> {
                ProductResponseModel responseModel = convertToProductResponseModel(product);
                // Ensure categoryIds and subcategoryIds are never null
                if (responseModel.getCategoryId() == null) {
                    responseModel.setCategoryId("");
                }
                if (responseModel.getSubcategoryId() == null) {
                    responseModel.setSubcategoryId("");
                }
                return responseModel;
            }).toList();
            return ResponseModel.success("Search results for '" + keyword + "'", products, searchResults);
        } catch (Exception e) {
            return ResponseModel.error("Error searching products: " + e.getMessage());
        }
    }
}
