package com.bidforsure.tools.supplier.repositories;

import com.bidforsure.tools.supplier.models.SupplierQuery;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupplierQueryRepo extends JpaRepository<SupplierQuery, Long> {
}
