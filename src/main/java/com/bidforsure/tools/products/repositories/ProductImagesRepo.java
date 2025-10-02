package com.bidforsure.tools.products.repositories;

import com.bidforsure.tools.enums.ProductsImageType;
import com.bidforsure.tools.products.models.Product;
import com.bidforsure.tools.products.models.ProductImages;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductImagesRepo extends JpaRepository<ProductImages,Long> {
    ProductImages findByProductAndProductsImageType(Product product, ProductsImageType productsImageType);
}
