package com.offleet.backend.supplier.services;

import com.offleet.backend.supplier.models.SupplierQuery;
import com.offleet.backend.supplier.repositories.SupplierQueryRepo;
import com.offleet.backend.common.utils.SearchRequestModel;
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
