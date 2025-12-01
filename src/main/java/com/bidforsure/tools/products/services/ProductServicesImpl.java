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
        return this.productRepo.findById(productId).orElse(null);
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
        return this.productRepo.findAllByCategories(categories, pageable);
    }

    @Override
    public Page<Product> findAllBySubcategory(long subcategoryId, int start, int size) {
        Pageable pageable = PageRequest.of(start,size);
        List<Subcategory> subcategories = new ArrayList<>();
        subcategories.add(new Subcategory(subcategoryId));
        return this.productRepo.findAllBySubcategories(subcategories, pageable);
    }

    @Override
    public void deleteProductImage(long imageId) {
        this.productImagesRepo.deleteById(imageId);
    }

    @Override
    public Page<Product> getAllProducts(int start, int size) {
        Pageable pageable = PageRequest.of(start,size);

        return this.productRepo.findAll(pageable);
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

            // Update prices - smart merge logic
            if (product.getPrices() != null && !product.getPrices().isEmpty()) {
                // Initialize prices list if null
                if (existingProduct.getPrices() == null) {
                    existingProduct.setPrices(new ArrayList<>());
                }

                for (ProductPrice newPrice : product.getPrices()) {
                    if (newPrice.getProductPriceId() > 0) {
                        // Update existing price entry
                        ProductPrice existingPrice = existingProduct.getPrices().stream()
                                .filter(p -> p.getProductPriceId() == newPrice.getProductPriceId())
                                .findFirst()
                                .orElse(null);
                        
                        if (existingPrice != null) {
                            existingPrice.setAmount(newPrice.getAmount());
                            existingPrice.setAmountDaily(newPrice.getAmountDaily());
                            existingPrice.setAmountWeekly(newPrice.getAmountWeekly());
                            existingPrice.setAmountMonthly(newPrice.getAmountMonthly());
                            existingPrice.setCity(newPrice.getCity());
                        }
                    } else {
                        // Add new price entry
                        newPrice.setProduct(existingProduct);
                        existingProduct.getPrices().add(newPrice);
                    }
                }
            }

            this.productRepo.save(existingProduct);
        }
    }
}
