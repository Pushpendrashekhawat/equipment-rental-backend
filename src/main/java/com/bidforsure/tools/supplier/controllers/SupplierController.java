package com.bidforsure.tools.supplier.controllers;

import com.bidforsure.tools.supplier.models.SupplierQuery;
import com.bidforsure.tools.supplier.services.SupplierQueryServices;
import com.bidforsure.tools.utils.ResponseModel;
import com.bidforsure.tools.utils.SearchRequestModel;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin
@RestController
@RequestMapping("supplierQuery")
@AllArgsConstructor
public class SupplierController {
    private SupplierQueryServices supplierQueryServices;

    @PostMapping("newQuery")
    ResponseEntity<?> newQuery(@RequestBody SupplierQuery supplierQuery){
        this.supplierQueryServices.newQuery(supplierQuery);
        return ResponseModel.success("Query Submitted Successfully");
    }

    @PostMapping("search")
    ResponseEntity<?> SearchQuery(@RequestBody SearchRequestModel searchRequest){
        Page<SupplierQuery> supplierQueries = this.supplierQueryServices.searchQuery(searchRequest);
        return ResponseModel.success("Query Submitted Successfully", supplierQueries);
    }

    @DeleteMapping("deleteById/{id}")
    ResponseEntity<?> deleteQuery(@PathVariable long id){
        this.supplierQueryServices.delete(id);
        return ResponseModel.deleted();
    }




}
