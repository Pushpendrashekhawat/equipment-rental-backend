package com.bidforsure.tools.products.repositories;

import com.bidforsure.tools.products.models.ProductPrice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductPriceRepo extends JpaRepository<ProductPrice,Long> {
}
