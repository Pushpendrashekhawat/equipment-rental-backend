package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.supplier.models.SupplierQuery;
import com.bidforsure.tools.utils.SearchRequestModel;
import org.springframework.data.domain.Page;

public interface SupplierQueryServices {
    Page<SupplierQuery> searchQuery(SearchRequestModel searchRequest);

    void newQuery(SupplierQuery supplierQuery);

    void delete(long id);
}
