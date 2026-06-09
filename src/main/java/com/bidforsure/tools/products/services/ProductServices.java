package com.bidforsure.tools.products.services;

import com.bidforsure.tools.enums.ProductsImageType;
import com.bidforsure.tools.products.models.*;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductServices {
    void saveProduct(Product product);
    Product getById(long productId);
    ProductImages getProductImageByProductIdAndType(long imageId, ProductsImageType productsImageType);
    ProductPrice getPriceDetailId(long priceId);
    void saveUpdateProductsImages(ProductImages productImages);
    Page<Product> findAllByCategory(long categoryId, int start, int size);
    Page<Product> findAllBySubcategory(long subcategoryId, int start, int size);
    void deleteProductImage(long imageId);
    Page<Product> getAllProducts(int start, int size);
    ProductImages getProductImageById(long productImageId);
    boolean deleteProductById(long productId);
    void updateProduct(Product product);
    Page<Product> searchProducts(String keyword, int start, int size);

}
