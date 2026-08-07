package com.bidforsure.tools.supplier.repositories;

import com.bidforsure.tools.supplier.dtos.SupplierEquipmentImageMetaDTO;
import com.bidforsure.tools.supplier.enums.ImageType;
import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.supplier.models.SupplierEquipment;
import com.bidforsure.tools.supplier.models.SupplierEquipmentImages;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface SupplierEquipmentImagesRepository extends JpaRepository<SupplierEquipmentImages, Long> {
    List<SupplierEquipmentImages> findByEquipment(SupplierEquipment equipment);
    List<SupplierEquipmentImages> findByEquipmentAndImageTypeInAndIsDeletedFalse(SupplierEquipment equipment, List<ImageType> imageTypes);
    Optional<SupplierEquipmentImages> findByImageIdAndEquipmentSupplier(Long imageId, Supplier supplier);

    Optional<SupplierEquipmentImages> findByImageIdAndIsDeletedFalse(Long imageId);

    /**
     * Metadata only — never selects image_data LOB.
     */
    @Query("""
        SELECT new com.bidforsure.tools.supplier.dtos.SupplierEquipmentImageMetaDTO(
            i.imageId, i.equipment.equipmentId, i.fileName, i.contentType, i.imageType)
        FROM SupplierEquipmentImages i
        WHERE i.equipment.equipmentId IN :equipmentIds
          AND i.isDeleted = false
        ORDER BY i.equipment.equipmentId, i.imageId
        """)
    List<SupplierEquipmentImageMetaDTO> findMetadataByEquipmentIdIn(@Param("equipmentIds") Collection<Long> equipmentIds);

    @Query("""
        SELECT CASE WHEN COUNT(i) > 0 THEN true ELSE false END
        FROM SupplierEquipmentImages i
        WHERE i.equipment.supplier.supplierId = :supplierId
          AND i.isDeleted = false
          AND i.equipment.isDeleted = false
          AND i.imageType IN :documentTypes
        """)
    boolean existsDocumentsForSupplier(
        @Param("supplierId") long supplierId,
        @Param("documentTypes") Collection<ImageType> documentTypes);
}

