package com.bidforsure.tools.products.repositories;

import com.bidforsure.tools.products.models.ProductPrice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductPriceRepo extends JpaRepository<ProductPrice,Long> {
}
