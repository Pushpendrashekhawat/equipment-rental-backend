package com.bidforsure.tools.supplier.repositories;

import com.bidforsure.tools.lead.models.LeadItem;
import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.supplier.models.SupplierLeadEnquiry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SupplierLeadEnquiryRepository extends JpaRepository<SupplierLeadEnquiry, Long> {
    boolean existsBySupplierAndLeadItem(Supplier supplier, LeadItem leadItem);
    Optional<SupplierLeadEnquiry> findBySupplierAndLeadItem(Supplier supplier, LeadItem leadItem);
}
