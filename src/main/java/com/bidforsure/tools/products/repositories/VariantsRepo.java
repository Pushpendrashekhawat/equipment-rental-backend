package com.bidforsure.tools.products.repositories;

import com.bidforsure.tools.products.models.Variants;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VariantsRepo extends JpaRepository<Variants,Long> {
}
