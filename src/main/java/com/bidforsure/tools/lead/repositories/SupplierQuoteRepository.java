package com.bidforsure.tools.lead.repositories;

import com.bidforsure.tools.lead.models.Lead;
import com.bidforsure.tools.lead.models.SupplierQuote;
import com.bidforsure.tools.supplier.models.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SupplierQuoteRepository extends JpaRepository<SupplierQuote, Long> {

    List<SupplierQuote> findByLead(Lead lead);

    List<SupplierQuote> findByLeadAndSupplier(Lead lead, Supplier supplier);
}
