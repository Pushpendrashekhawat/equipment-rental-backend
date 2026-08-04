package com.bidforsure.tools.lead.controllers;

import com.bidforsure.tools.lead.dtos.AdminLeadDetailsResponse;
import com.bidforsure.tools.lead.dtos.AssignSupplierRequest;
import com.bidforsure.tools.lead.dtos.CreateLeadRequest;
import com.bidforsure.tools.lead.dtos.LeadItemDetailsResponseDTO;
import com.bidforsure.tools.lead.dtos.LeadListingResponseDTO;
import com.bidforsure.tools.lead.dtos.MatchActionResponse;
import com.bidforsure.tools.lead.service.LeadService;
import com.bidforsure.tools.users.models.User;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@CrossOrigin
@RestController
@RequestMapping("api/v1/lead")
@AllArgsConstructor
@Slf4j
public class LeadsController {

    private final LeadService leadService;

    @Secured("ROLE_SUPPLIER")
    @GetMapping("/all")
    public ResponseEntity<Page<LeadListingResponseDTO>> getAllLeads(@PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(leadService.getAllLeads(pageable));
    }

    @Secured("ROLE_SUPPLIER")
    @GetMapping("/supplier/all")
    public ResponseEntity<Page<LeadListingResponseDTO>> getSupplierLeads(Authentication authentication,
                                                                         @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(leadService.getSupplierLeads((User) authentication.getPrincipal(), pageable));
    }

    @Secured("ROLE_SUPPLIER")
    @GetMapping("/items/{leadItemId}")
    public ResponseEntity<LeadItemDetailsResponseDTO> getLeadItemDetails(@PathVariable Long leadItemId,
                                                                         @RequestParam(defaultValue = "false") boolean myLead) {
        return ResponseEntity.ok(leadService.getLeadItemDetails(leadItemId, myLead));
    }

    @Secured("ROLE_RENTER")
    @PostMapping("/create")
    public ResponseEntity<?> createLead(Authentication authentication, @Valid @RequestBody CreateLeadRequest request) {
        return ResponseEntity.ok(leadService.createLead((User) authentication.getPrincipal(), request));
    }

    @Secured("ROLE_ADMIN")
    @PostMapping("/admin/create")
    public ResponseEntity<?> createLeadAdmin(Authentication authentication, @Valid @RequestBody CreateLeadRequest request) {
        return ResponseEntity.ok(leadService.createLeadByAdmin((User) authentication.getPrincipal(), request));
    }

    @Secured("ROLE_ADMIN")
    @GetMapping("/admin/all")
    public ResponseEntity<Page<AdminLeadDetailsResponse>> getAllLeadsAdmin(@PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(leadService.getAllAdminCreatedLeads(pageable));
    }

    /**
     * Ops: verify/qualify a lead and run initial nearest-first supplier matching.
     */
    @Secured("ROLE_ADMIN")
    @PostMapping("/{leadId}/qualify")
    public ResponseEntity<MatchActionResponse> qualifyLead(@PathVariable Long leadId) {
        return ResponseEntity.ok(leadService.qualifyLead(leadId));
    }

    /**
     * Ops: force expand the supplier search for a lead item (hybrid rematch).
     */
    @Secured("ROLE_ADMIN")
    @PostMapping("/items/{leadItemId}/expand-match")
    public ResponseEntity<MatchActionResponse> expandMatch(@PathVariable Long leadItemId) {
        return ResponseEntity.ok(leadService.expandMatch(leadItemId));
    }

    /**
     * Ops: manually assign a supplier equipment to a lead item (unverified allowed).
     */
    @Secured("ROLE_ADMIN")
    @PostMapping("/items/{leadItemId}/assign-supplier")
    public ResponseEntity<MatchActionResponse> assignSupplier(@PathVariable Long leadItemId,
                                                              @RequestBody AssignSupplierRequest request) {
        return ResponseEntity.ok(leadService.assignSupplier(leadItemId, request));
    }
}
