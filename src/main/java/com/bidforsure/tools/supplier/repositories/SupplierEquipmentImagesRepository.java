package com.bidforsure.tools.supplier.repositories;

import com.bidforsure.tools.supplier.models.SupplierEquipment;
import com.bidforsure.tools.supplier.models.SupplierEquipmentImages;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SupplierEquipmentImagesRepository extends JpaRepository<SupplierEquipmentImages, Long> {
    List<SupplierEquipmentImages> findByEquipment(SupplierEquipment equipment);
}

