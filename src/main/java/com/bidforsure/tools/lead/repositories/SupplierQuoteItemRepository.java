package com.bidforsure.tools.lead.repositories;

import com.bidforsure.tools.lead.models.SupplierQuote;
import com.bidforsure.tools.lead.models.SupplierQuoteItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SupplierQuoteItemRepository extends JpaRepository<SupplierQuoteItem, Long> {

    List<SupplierQuoteItem> findBySupplierQuote(SupplierQuote supplierQuote);
}
