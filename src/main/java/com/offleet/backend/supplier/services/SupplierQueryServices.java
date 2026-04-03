package com.offleet.backend.supplier.services;

import com.offleet.backend.supplier.models.SupplierQuery;
import com.offleet.backend.common.utils.SearchRequestModel;
import org.springframework.data.domain.Page;

public interface SupplierQueryServices {
    Page<SupplierQuery> searchQuery(SearchRequestModel searchRequest);

    void newQuery(SupplierQuery supplierQuery);

    void delete(long id);
}
