package com.bidforsure.tools.products.controllers;

import com.bidforsure.tools.categories.models.Category;
import com.bidforsure.tools.categories.models.Subcategory;
import com.bidforsure.tools.products.models.*;
import com.bidforsure.tools.products.services.ProductServices;
import com.bidforsure.tools.settings.models.City;
import com.bidforsure.tools.utils.FileUtils;
import com.bidforsure.tools.utils.ResponseModel;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@CrossOrigin
@RestController
@RequestMapping("product")
@AllArgsConstructor
public class ProductController {
    private ProductServices productServices;


    /**
     * Add product all details in one with images
     *
     * @param productDetails - product details with their variant and price
     * @param prodPriImg     - product Primary Image
     * @param proSecImg      - list of product secondary images
     * @param variantImages  - list of all product Secondary image
     * @return status doe 201 as created
     */
    @PostMapping("add")
    public ResponseEntity<?> addProduct(@RequestParam String productDetails, @RequestParam MultipartFile prodPriImg, @RequestParam MultipartFile[] proSecImg, @RequestParam MultipartFile[] variantImages) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            AddProductModel addProductModel = objectMapper.readValue(productDetails, new TypeReference<AddProductModel>() {
            });

            //------------productImage
            List<ProductImages> productImages = new ArrayList<>();
            // -- PrimaryImage ----
            ProductImages primaryImage = new ProductImages();
            primaryImage.setImageName(prodPriImg.getOriginalFilename());
            primaryImage.setImageType(prodPriImg.getContentType());
            primaryImage.setImage(FileUtils.compressFile(prodPriImg.getBytes()));
            productImages.add(primaryImage);
            for (MultipartFile item : proSecImg) {
                ProductImages secondaryImage = new ProductImages();
                secondaryImage.setImageName(item.getOriginalFilename());
                secondaryImage.setImageType(item.getContentType());
                secondaryImage.setImage(FileUtils.compressFile(item.getBytes()));
                productImages.add(secondaryImage);
            }
            List<ProductImages> savedImages = this.productServices.saveProductsImages(productImages);
            Long primaryImageId = 0L;
            Set<Long> secondaryImages = new HashSet<>();
            for (ProductImages img : savedImages) {
                if (img.getImageName().equalsIgnoreCase(addProductModel.getPrimaryImageName()))
                    primaryImageId = img.getProductImageId();
                else secondaryImages.add(img.getProductImageId());
            }

            List<VariantImages> savedVariantImages = this.productServices.saveVariantImages(variantImages);
            Map<String, Long> variantImgMapped = new HashMap<>();
            for (VariantImages item : savedVariantImages) {
                variantImgMapped.put(item.getImageName(), item.getImageId());
            }
            // -- productImage ----

            // -----------product details
            Product product = new Product();
            product.setName(addProductModel.getName());
            product.setDescription(addProductModel.getDescription());
            product.setShortDescription(addProductModel.getShortDescription());
            product.setAdditionalDescription(addProductModel.getAdditionalDescription());
            product.setPrimaryImage(primaryImageId);
            product.setSecondaryImagesId(secondaryImages);
            // ---- ProductCategoryMap--------------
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
            // ---- ProductCategoryMap--------------

            Product savedProduct = this.productServices.saveProduct(product);

            // -------------Variant-------------
            for (AddProductModel.VariantData item : addProductModel.getVariants()) {
                Variants newVariant = new Variants();
                newVariant.setName(item.getName());
                newVariant.setDescription(item.getDescription());
                newVariant.setShortDescription(item.getShortDescription());
                newVariant.setAdditionalSpecs(item.getAdditionalSpecs());
                newVariant.setGeneralPrice(item.getGeneralPrice());
                newVariant.setProduct(savedProduct);
                newVariant.setPrimaryImage(variantImgMapped.get(item.getPrimaryImage()));
                Set<Long> secImg = new HashSet<>();
                for (String img : item.getSecondaryImageName())
                    secImg.add(variantImgMapped.get(img));
                newVariant.setSecondaryImagesId(secImg);
                Variants savedVariant = this.productServices.saveVariant(newVariant);
                // ----product prices----
                List<ProductPrice> productPriceList = new ArrayList<>();
                for (AddProductModel.VariantData.PriceList priceItem : item.getPriceList()) {
                    ProductPrice productPrice = new ProductPrice();
                    productPrice.setCity(new City(priceItem.getCityId()));
                    productPrice.setAmount(item.getGeneralPrice());
                    productPrice.setAmountDaily(priceItem.getAmountDaily());
                    productPrice.setAmountWeekly(priceItem.getAmountWeekly());
                    productPrice.setAmountMonthly(priceItem.getAmountMonthly());
                    productPrice.setVariant(savedVariant);
                    productPriceList.add(productPrice);
                }
                List<ProductPrice> savedProductPricesList = this.productServices.saveProductPriceList(productPriceList);
                newVariant.setPrices(savedProductPricesList);
                // ----End product prices----
            }
            // -------------End Variant-------------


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
        return ResponseModel.sendMedia(productImages.getImage(), productImages.getImageType());
    }

    /**
     * Get Variant Images
     *
     * @param imageId variant image Id given as primaryImage or secondaryImage List
     * @return image
     */
    @GetMapping("variantImage/{imageId}")
    ResponseEntity<?> getVariantImage(@PathVariable long imageId) {
        VariantImages variantImages = this.productServices.getVariantImageById(imageId);
        return ResponseModel.sendMedia(variantImages.getImage(), variantImages.getImageType());
    }

    /**
     * Get All variants of a product
     * @param productId productId
     * @return
     */
    @GetMapping("variants/{productId}")
    ResponseEntity<?> getVariantByProduct(@PathVariable long productId) {
        List<Variants> variantsList = this.productServices.getVariantByProductId(productId);
        return ResponseModel.success("Variant by productId", variantsList);
    }

    /**
     * Specific Variant details by id
     * @param variantId - variantId
     * @return
     */
    @GetMapping("variantDetail/{variantId}")
    ResponseEntity<?> getVariantDetailById(@PathVariable long variantId) {
        Variants variant = this.productServices.getVariantId(variantId);
        return ResponseModel.success("Variant by productId", variant);
    }

    /**
     * Variant price List by variantId
     * @param variantId - variant Id
     * @return PriceList
     */
    @GetMapping("prices/{variantId}")
    ResponseEntity<?> getVariantPriceByVariantId(@PathVariable long variantId) {
        List<ProductPrice> pricesList = this.productServices.getPricesByVariantId(variantId);
        return ResponseModel.success("Variant by productId", pricesList);
    }

    /**
     * Get specific price Details by id
     * @param priceId - priceId
     * @return price details
     */
    @GetMapping("pricesDetail/{priceId}")
    ResponseEntity<?> getVariantPriceDetailById(@PathVariable long priceId) {
        ProductPrice productPrice = this.productServices.getPriceDetailId(priceId);
        return ResponseModel.success("Variant by productId", productPrice);
    }

}

