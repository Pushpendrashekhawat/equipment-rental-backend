package com.bidforsure.tools.lead.repositories;

import com.bidforsure.tools.lead.models.LeadItem;
import com.bidforsure.tools.lead.models.LeadItemMapping;
import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.supplier.models.SupplierEquipment;
import io.micrometer.common.KeyValues;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface LeadItemMappingRepository extends JpaRepository<LeadItemMapping, Long> {
    Page<LeadItemMapping> findBySupplierEquipment_Supplier(Supplier supplier, Pageable pageable);
    Set<LeadItemMapping> findByLeadItem(LeadItem leadItem);
    List<LeadItemMapping> findBySupplierEquipment(SupplierEquipment supplierEquipment);
}

