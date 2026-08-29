package com.bidforsure.tools.lead.controllers;

import com.bidforsure.tools.lead.dtos.AdminLeadDetailsResponse;
import com.bidforsure.tools.lead.dtos.AssignSupplierRequest;
import com.bidforsure.tools.lead.dtos.CreateLeadRequest;
import com.bidforsure.tools.lead.dtos.LeadItemDetailsResponseDTO;
import com.bidforsure.tools.lead.dtos.LeadListingResponseDTO;
import com.bidforsure.tools.lead.dtos.LeadSearchFilterDTO;
import com.bidforsure.tools.lead.dtos.MatchActionResponse;
import com.bidforsure.tools.lead.dtos.NonQualifyRequest;
import com.bidforsure.tools.lead.enums.LeadStatus;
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
    public ResponseEntity<Page<LeadListingResponseDTO>> getAllLeads(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long subcategoryId,
            @RequestParam(required = false) String categoryName,
            @RequestParam(required = false) String subCategoryName,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String productName,
            @RequestParam(required = false) Long leadId,
            @RequestParam(required = false) String leadNumber,
            @RequestParam(required = false) String leadTitle,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String model,
            @PageableDefault(size = 10) Pageable pageable) {

        LeadSearchFilterDTO filter = LeadSearchFilterDTO.builder()
                .categoryId(categoryId)
                .categoryName(categoryName)
                .subcategoryName(subCategoryName)
                .subcategoryId(subcategoryId)
                .location(location)
                .productName(productName)
                .leadId(leadId)
                .leadNumber(leadNumber)
                .leadTitle(leadTitle)
                .city(city)
                .state(state)
                .brand(brand)
                .model(model)
                .build();

        return ResponseEntity.ok(leadService.getAllLeads(filter, pageable));
    }

    @Secured("ROLE_SUPPLIER")
    @GetMapping("/supplier/all")
    public ResponseEntity<Page<LeadListingResponseDTO>> getSupplierLeads(Authentication authentication,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long subcategoryId,
            @RequestParam(required = false) String categoryName,
            @RequestParam(required = false) String subCategoryName,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String productName,
            @RequestParam(required = false) Long leadId,
            @RequestParam(required = false) String leadNumber,
            @RequestParam(required = false) String leadTitle,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String model,
            @PageableDefault(size = 10) Pageable pageable) {

        LeadSearchFilterDTO filter = LeadSearchFilterDTO.builder()
            .categoryId(categoryId)
            .subcategoryId(subcategoryId)
            .categoryName(categoryName)
            .subcategoryName(subCategoryName)
            .location(location)
            .productName(productName)
            .leadId(leadId)
            .leadNumber(leadNumber)
            .leadTitle(leadTitle)
            .city(city)
            .state(state)
            .brand(brand)
            .model(model)
            .build();

        return ResponseEntity.ok(leadService.getSupplierLeads((User) authentication.getPrincipal(), filter, pageable));
    }

    @Secured("ROLE_SUPPLIER")
    @GetMapping("/items/{leadItemId}")
    public ResponseEntity<LeadItemDetailsResponseDTO> getLeadItemDetails(Authentication authentication, @PathVariable Long leadItemId,
                                                                         @RequestParam(defaultValue = "false") boolean myLead) {
        return ResponseEntity.ok(leadService.getLeadItemDetails((User) authentication.getPrincipal(), leadItemId, myLead));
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

    /**
     * Ops list: all non-deleted leads (not only admin-created). Optional status filter.
     * GET /api/v1/lead/admin/all?status=NEW&page=0&size=10
     */
    @Secured("ROLE_ADMIN")
    @GetMapping("/admin/all")
    public ResponseEntity<Page<AdminLeadDetailsResponse>> getAllLeadsAdmin(
            @RequestParam(required = false) LeadStatus status,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(leadService.getAllLeadsForAdmin(status, pageable));
    }

    /**
     * Ops detail with match state and supplier mappings.
     * GET /api/v1/lead/admin/{leadId}
     */
    @Secured("ROLE_ADMIN")
    @GetMapping("/admin/{leadId}")
    public ResponseEntity<AdminLeadDetailsResponse> getLeadAdminDetails(@PathVariable Long leadId) {
        return ResponseEntity.ok(leadService.getLeadAdminDetails(leadId));
    }

    /**
     * Ops: update lead (create-form parity). Rematches when match-critical fields change;
     * existing supplier mappings are kept.
     * PUT /api/v1/lead/admin/{leadId}
     */
    @Secured("ROLE_ADMIN")
    @PutMapping("/admin/{leadId}")
    public ResponseEntity<?> updateLeadAdmin(@PathVariable Long leadId,
                                             @Valid @RequestBody CreateLeadRequest request) {
        return ResponseEntity.ok(leadService.updateLeadByAdmin(leadId, request));
    }

    /**
     * Ops: hard-delete lead when no supplier quotes exist.
     * Matched-only leads may be deleted; quoted leads must use non-qualify.
     * DELETE /api/v1/lead/admin/{leadId}
     */
    @Secured("ROLE_ADMIN")
    @DeleteMapping("/admin/{leadId}")
    public ResponseEntity<?> hardDeleteLeadAdmin(@PathVariable Long leadId) {
        leadService.hardDeleteLeadByAdmin(leadId);
        return ResponseEntity.ok(java.util.Map.of(
            "message", "Lead permanently deleted",
            "leadId", leadId
        ));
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
     * Ops: mark lead as non-qualified at any lifecycle stage (stops matching).
     * Optional body: {@code { "remarks": "..." }}.
     */
    @Secured("ROLE_ADMIN")
    @PostMapping("/{leadId}/non-qualify")
    public ResponseEntity<MatchActionResponse> nonQualifyLead(
            @PathVariable Long leadId,
            @RequestBody(required = false) NonQualifyRequest request) {
        return ResponseEntity.ok(leadService.nonQualifyLead(leadId, request));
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
