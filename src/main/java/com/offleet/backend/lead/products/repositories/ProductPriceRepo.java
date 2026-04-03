package com.offleet.backend.lead.products.repositories;

import com.offleet.backend.lead.products.models.ProductPrice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductPriceRepo extends JpaRepository<ProductPrice,Long> {
}
