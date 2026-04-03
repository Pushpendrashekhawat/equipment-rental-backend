package com.offleet.backend.lead.products.repositories;

import com.offleet.backend.common.enums.ProductsImageType;
import com.offleet.backend.lead.products.models.Product;
import com.offleet.backend.lead.products.models.ProductImages;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductImagesRepo extends JpaRepository<ProductImages,Long> {
    ProductImages findByProductAndProductsImageType(Product product, ProductsImageType productsImageType);
}
