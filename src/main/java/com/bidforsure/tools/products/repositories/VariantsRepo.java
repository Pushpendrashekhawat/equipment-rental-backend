package com.bidforsure.tools.products.repositories;

import com.bidforsure.tools.products.models.Product;
import com.bidforsure.tools.products.models.Variants;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VariantsRepo extends JpaRepository<Variants,Long> {
    List<Variants> findAllByProduct(Product product);
}
