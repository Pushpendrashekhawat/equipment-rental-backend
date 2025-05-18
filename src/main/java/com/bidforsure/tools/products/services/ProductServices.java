package com.bidforsure.tools.products.services;

import com.bidforsure.tools.products.models.*;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ProductServices {
    Product saveProduct(Product product);

    Product getById(long productId);

    ProductImages getProductImageById(long imageId);

    ProductPrice getPriceDetailId(long priceId);

    ProductImages saveUpdateProductsImages(ProductImages productImages);

    Page<Product> findAllByCategory(long categoryId, int start, int size);

    Page<Product> findAllBySubcategory(long subcategoryId, int start, int size);

    void deleteProductImage(long imageId);
}
