package com.bidforsure.tools.supplier.repositories;

import com.bidforsure.tools.supplier.enums.ImageType;
import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.supplier.models.SupplierEquipment;
import com.bidforsure.tools.supplier.models.SupplierEquipmentImages;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SupplierEquipmentImagesRepository extends JpaRepository<SupplierEquipmentImages, Long> {
    List<SupplierEquipmentImages> findByEquipment(SupplierEquipment equipment);
    List<SupplierEquipmentImages> findByEquipmentAndImageTypeInAndIsDeletedFalse(SupplierEquipment equipment, List<ImageType> imageTypes);
    Optional<SupplierEquipmentImages> findByImageIdAndEquipmentSupplier(Long imageId, Supplier supplier);
}

