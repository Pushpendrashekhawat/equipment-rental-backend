package com.bidforsure.tools.lead.repositories;

import com.bidforsure.tools.lead.models.SupplierQuoteItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SupplierQuoteItemRepository extends JpaRepository<SupplierQuoteItem, Long> {
    Optional<SupplierQuoteItem> findByLeadItemLeadItemIdAndSupplierSupplierId(Long leadItemId, Long supplierId);
}
