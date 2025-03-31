package com.bidforsure.tools.products.repositories;

import com.bidforsure.tools.products.models.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepo extends JpaRepository<Product,Long> {
}
