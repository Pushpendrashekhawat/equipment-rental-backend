package com.bidforsure.tools.products.services;

import com.bidforsure.tools.enums.ProductsImageType;
import com.bidforsure.tools.products.models.*;
import com.bidforsure.tools.utils.SearchRequestModel;
import org.springframework.data.domain.Page;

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

    Page<Product> searchProduct(SearchRequestModel searchRequest);
}
