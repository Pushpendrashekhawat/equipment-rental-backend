package com.bidforsure.tools.products.services;

import com.bidforsure.tools.categories.models.Category;
import com.bidforsure.tools.categories.models.Subcategory;
import com.bidforsure.tools.enums.ProductsImageType;
import com.bidforsure.tools.products.models.*;
import com.bidforsure.tools.products.repositories.*;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class ProductServicesImpl implements ProductServices {
    private ProductRepo productRepo;
    private ProductPriceRepo productPriceRepo;
    private ProductImagesRepo productImagesRepo;

    @Override
    public void saveProduct(Product product) {

        this.productRepo.save(product);
    }

    @Override
    public Product getById(long productId) {
        Product product = this.productRepo.findById(productId).orElse(null);
        if (product != null) {
            filterDeletedPrices(product);
        }
        return product;
    }

    /**
     * Helper method to filter out deleted prices from a product
     * Removes price entries where isDeleted = true
     */
    private void filterDeletedPrices(Product product) {
        if (product.getPrices() != null) {
            List<ProductPrice> activePrices = product.getPrices().stream()
                    .filter(price -> !price.isDeleted())
                    .collect(Collectors.toList());
            product.setPrices(activePrices);
        }
    }

    /**
     * Helper method to filter deleted prices from a list of products
     */
    private void filterDeletedPricesFromList(List<Product> products) {
        if (products != null) {
            products.forEach(this::filterDeletedPrices);
        }
    }



    @Override
    public ProductImages getProductImageByProductIdAndType(long imageId, ProductsImageType productsImageType) {
        return this.productImagesRepo.findByProductAndProductsImageType(new Product(imageId), productsImageType);
    }


    @Override
    public ProductPrice getPriceDetailId(long priceId) {
        return this.productPriceRepo.findById(priceId).orElse(null);
    }

    @Override
    public void saveUpdateProductsImages(ProductImages productImages) {
        this.productImagesRepo.save(productImages);
    }

    @Override
    public Page<Product> findAllByCategory(long categoryId, int start, int size) {
        Pageable pageable = PageRequest.of(start,size);
        List<Category> categories = new ArrayList<>();
        categories.add(new Category(categoryId));
        Page<Product> products = this.productRepo.findAllByCategories(categories, pageable);
        filterDeletedPricesFromList(products.getContent());
        return products;
    }

    @Override
    public Page<Product> findAllBySubcategory(long subcategoryId, int start, int size) {
        Pageable pageable = PageRequest.of(start,size);
        List<Subcategory> subcategories = new ArrayList<>();
        subcategories.add(new Subcategory(subcategoryId));
        Page<Product> products = this.productRepo.findAllBySubcategories(subcategories, pageable);
        filterDeletedPricesFromList(products.getContent());
        return products;
    }

    @Override
    public void deleteProductImage(long imageId) {
        this.productImagesRepo.deleteById(imageId);
    }

    @Override
    public Page<Product> getAllProducts(int start, int size) {
        Pageable pageable = PageRequest.of(start,size);
        Page<Product> products = this.productRepo.findAll(pageable);
        filterDeletedPricesFromList(products.getContent());
        return products;
    }

    @Override
    public ProductImages getProductImageById(long productImageId) {
        return this.productImagesRepo.findById(productImageId).orElse(null);
    }

    @Override
    public boolean deleteProductById(long productId) {
        try {
            this.productRepo.deleteById(productId);
            return true;
        } catch (Exception e) {
           return false;
        }
    }

    @Override
    public void updateProduct(Product product) {
        Product existingProduct = this.productRepo.findById(product.getId()).orElse(null);
        if (existingProduct != null) {
            // Update basic fields
            existingProduct.setName(product.getName());
            existingProduct.setDescription(product.getDescription());
            existingProduct.setShortDescription(product.getShortDescription());
            existingProduct.setAdditionalDescription(product.getAdditionalDescription());

            // Update categories
            existingProduct.setCategories(product.getCategories());

            // Update subcategories
            existingProduct.setSubcategories(product.getSubcategories());

            // Images are NOT updated via this endpoint - preserve existing images
            // Images are managed separately via dedicated endpoints:
            // - PUT /product/replaceMainImage
            // - PUT /product/addProductOthersImage
            // - DELETE /product/productImage/{productImageId}
            // IMPORTANT: Do NOT call existingProduct.setImages() here!
            // With orphanRemoval=true, setting images to null/empty would DELETE all images.
            // existingProduct.getImages() remains unchanged - images are preserved automatically.

            // Update prices with simple logic:
            // 1. Soft delete prices not in request
            // 2. Update existing prices (has productPriceId)
            // 3. Add new prices (no productPriceId)
            if (product.getPrices() != null) {
                // Initialize prices list if null
                if (existingProduct.getPrices() == null) {
                    existingProduct.setPrices(new ArrayList<>());
                }

                // Get IDs from request (only those with productPriceId != null)
                Set<Long> requestPriceIds = product.getPrices().stream()
                        .filter(p -> p.getProductPriceId() != null)
                        .map(ProductPrice::getProductPriceId)
                        .collect(Collectors.toSet());

                // 1. SOFT DELETE: Mark existing prices not in request as deleted
                for (ProductPrice existingPrice : existingProduct.getPrices()) {
                    if (existingPrice.getProductPriceId() != null && !requestPriceIds.contains(existingPrice.getProductPriceId())) {
                        existingPrice.setDeleted(true); // Soft delete using isDeleted flag
                        // Explicitly save to ensure deletion flag is persisted
                        this.productPriceRepo.save(existingPrice);
                    }
                }

                // 2. UPDATE existing and 3. ADD new prices
                for (ProductPrice newPrice : product.getPrices()) {
                    if (newPrice.getProductPriceId() != null) {
                        // UPDATE: Find and update existing price entry
                        ProductPrice existingPrice = existingProduct.getPrices().stream()
                                .filter(p -> newPrice.getProductPriceId().equals(p.getProductPriceId()))
                                .findFirst()
                                .orElse(null);

                        if (existingPrice != null) {
                            existingPrice.setAmount(newPrice.getAmount());
                            existingPrice.setAmountDaily(newPrice.getAmountDaily());
                            existingPrice.setAmountWeekly(newPrice.getAmountWeekly());
                            existingPrice.setAmountMonthly(newPrice.getAmountMonthly());
                            existingPrice.setCity(newPrice.getCity());
                            existingPrice.setDeleted(false); // Ensure it's not deleted
                            // Explicitly save to ensure changes are persisted
                            this.productPriceRepo.save(existingPrice);
                        }
                    } else {
                        // ADD: Create new price entry
                        newPrice.setProduct(existingProduct);
                        newPrice.setDeleted(false); // New entries are not deleted
                        existingProduct.getPrices().add(newPrice);
                    }
                }
            }

            this.productRepo.save(existingProduct);
        }
    }
}
