package com.bidforsure.tools.supplier.controllers;

import com.bidforsure.tools.constant.AppConstant;
import com.bidforsure.tools.smsGateway.EmailService;
import com.bidforsure.tools.supplier.models.SupplierQuery;
import com.bidforsure.tools.supplier.services.SupplierLeadEnquiryService;
import com.bidforsure.tools.supplier.services.SupplierQueryServices;
import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.utils.ResponseModel;
import com.bidforsure.tools.utils.SearchRequestModel;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@CrossOrigin
@RestController
@RequestMapping("supplierQuery")
@AllArgsConstructor
public class SupplierController {
    private SupplierQueryServices supplierQueryServices;
    private EmailService emailService;
    private SupplierLeadEnquiryService supplierLeadEnquiryService;

    @PostMapping("newQuery")
    ResponseEntity<?> newQuery(@RequestBody SupplierQuery supplierQuery) {


        Map<String, Object> mailData = Map.of(
            "supplier", supplierQuery,
            AppConstant.SUBMITTED_AT, java.time.LocalDateTime.now()
        );

        boolean mailSent = emailService.sendMail(
            emailService.getSupportEmail(), AppConstant.SUPPLIER_NOTIFICATION_TEMPLATE + supplierQuery.getCompanyName(),
            AppConstant.SUPPLIER_ADMIN_NOTIFICATION_TEMPLATE, mailData,
            null);

        if (!mailSent) {
            return ResponseModel.error(AppConstant.QUERY_SUBMIT_FAILED);
        }
        this.supplierQueryServices.newQuery(supplierQuery);

        return ResponseModel.success(AppConstant.SUPPLIER_INQUIRY_SUBMITTED_SUCCESS);
    }

    @PostMapping("search")
    ResponseEntity<?> SearchQuery(@RequestBody SearchRequestModel searchRequest) {
        Page<SupplierQuery> supplierQueries = this.supplierQueryServices.searchQuery(searchRequest);
        return ResponseModel.success(AppConstant.QUERY_SUBMITTED_SUCCESS, supplierQueries);
    }

    @DeleteMapping("deleteById/{id}")
    ResponseEntity<?> deleteQuery(@PathVariable long id) {
        this.supplierQueryServices.delete(id);
        return ResponseModel.deleted();
    }

    @PostMapping("/{leadItemId}/enquiry")
    @Secured("ROLE_SUPPLIER")
    public ResponseEntity<?> createEnquiry(@PathVariable Long leadItemId, Authentication authentication) {
        String response = supplierLeadEnquiryService.createEnquiry(leadItemId, (User) authentication.getPrincipal());
        return ResponseModel.success(AppConstant.QUERY_SUBMITTED_SUCCESS, response);
    }

    @GetMapping("/{leadItemId}/enquiry/check")
    @Secured("ROLE_SUPPLIER")
    public ResponseEntity<?> checkEnquiry(@PathVariable Long leadItemId, Authentication authentication) {
        boolean alreadySent = supplierLeadEnquiryService.isEnquiryAlreadySent(leadItemId, (User) authentication.getPrincipal());
        return ResponseModel.success("Fetched Successfully", Map.of("alreadySent", alreadySent));
    }
}
