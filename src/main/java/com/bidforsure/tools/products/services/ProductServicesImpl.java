package com.bidforsure.tools.products.services;

import com.bidforsure.tools.categories.models.Category;
import com.bidforsure.tools.categories.models.Subcategory;
import com.bidforsure.tools.enums.ProductsImageType;
import com.bidforsure.tools.products.models.Product;
import com.bidforsure.tools.products.models.ProductImages;
import com.bidforsure.tools.products.models.ProductPrice;
import com.bidforsure.tools.products.repositories.ProductImagesRepo;
import com.bidforsure.tools.products.repositories.ProductPriceRepo;
import com.bidforsure.tools.products.repositories.ProductRepo;
import com.bidforsure.tools.utils.SearchRequestModel;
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
        Pageable pageable = PageRequest.of(start, size);
        List<Category> categories = new ArrayList<>();
        categories.add(new Category(categoryId));
        return this.productRepo.findAllByCategories(categories, pageable);
    }

    @Override
    public Page<Product> findAllBySubcategory(long subcategoryId, int start, int size) {
        Pageable pageable = PageRequest.of(start, size);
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
        Pageable pageable = PageRequest.of(start, size);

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
    public Page<Product> searchProduct(SearchRequestModel searchRequest) {
        Pageable pageable = PageRequest.of(searchRequest.getStart(), searchRequest.getSize());
        if (searchRequest.getCategoryId() > 0) {
            List<Category> categories = new ArrayList<>();
            categories.add(new Category(searchRequest.getCategoryId()));
            return this.productRepo.findAllByCategories(categories, pageable);
        } else if (searchRequest.getSubcategoryId() > 0) {
            List<Subcategory> subcategories = new ArrayList<>();
            subcategories.add(new Subcategory(searchRequest.getSubcategoryId()));
            return this.productRepo.findAllBySubcategories(subcategories, pageable);
        } else if (!searchRequest.getKeyword().isEmpty()) {
            return this.productRepo.findByNameContainingIgnoreCase(searchRequest.getKeyword(), pageable);
        } else return this.productRepo.findAll(pageable);
    }
}
