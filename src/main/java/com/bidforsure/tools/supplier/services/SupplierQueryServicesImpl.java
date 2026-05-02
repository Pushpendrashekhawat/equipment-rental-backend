package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.supplier.models.SupplierQuery;
import com.bidforsure.tools.supplier.repositories.SupplierQueryRepo;
import com.bidforsure.tools.utils.SearchRequestModel;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@AllArgsConstructor
@Service
public class SupplierQueryServicesImpl implements SupplierQueryServices{
    private SupplierQueryRepo supplierQueryRepo;

    @Override
    public Page<SupplierQuery> searchQuery(SearchRequestModel searchRequest) {
        Pageable pageable = PageRequest.of(searchRequest.getStart(), searchRequest.getSize());
        String keyword = searchRequest.getKeyword();
        if (keyword == null || keyword.isBlank()) {
            return this.supplierQueryRepo.findAll(pageable);
        }
        return this.supplierQueryRepo
                .findByFullNameContainingIgnoreCaseOrCompanyNameContainingIgnoreCaseOrEquipmentTypeContainingIgnoreCase(
                        keyword, keyword, keyword, pageable);
    }

    @Override
    public void newQuery(SupplierQuery supplierQuery) {
        this.supplierQueryRepo.save(supplierQuery);
    }

    @Override
    public void delete(long id) {
        this.supplierQueryRepo.deleteById(id);
    }
}
