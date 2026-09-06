package com.bidforsure.tools.lead.repositories;

import com.bidforsure.tools.lead.models.LeadItem;
import com.bidforsure.tools.lead.models.LeadItemMapping;
import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.supplier.models.SupplierEquipment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface LeadItemMappingRepository extends JpaRepository<LeadItemMapping, Long> {
    Page<LeadItemMapping> findBySupplierEquipment_SupplierOrderByLeadItem_CreatedDateDesc(Supplier supplier, Pageable pageable);
    Set<LeadItemMapping> findByLeadItem(LeadItem leadItem);
    List<LeadItemMapping> findBySupplierEquipment(SupplierEquipment supplierEquipment);

    @Modifying(clearAutomatically = true)
    @Query("DELETE FROM LeadItemMapping m WHERE m.leadItem.lead.leadId = :leadId")
    void deleteByLeadId(@Param("leadId") Long leadId);

    List<LeadItemMapping> findByLeadItemAndSupplierEquipment_Supplier(LeadItem leadItem, Supplier supplier);
    Optional<LeadItemMapping> findByLeadItem_LeadItemIdAndSupplierEquipment_Supplier(Long id, Supplier supplier);
    long countBySupplierEquipment_SupplierAndIsReadFalse(Supplier supplier);
}
