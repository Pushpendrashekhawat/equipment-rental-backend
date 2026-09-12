package com.bidforsure.tools.lead.service;

import com.bidforsure.tools.lead.dtos.AdminLeadDetailsResponse;
import com.bidforsure.tools.lead.dtos.AssignSupplierRequest;
import com.bidforsure.tools.lead.dtos.CreateLeadRequest;
import com.bidforsure.tools.lead.dtos.CreateLeadResponse;
import com.bidforsure.tools.lead.dtos.LeadItemDetailsResponseDTO;
import com.bidforsure.tools.lead.dtos.LeadListingResponseDTO;
import com.bidforsure.tools.lead.dtos.LeadSearchFilterDTO;
import com.bidforsure.tools.lead.dtos.MatchActionResponse;
import com.bidforsure.tools.lead.dtos.NonQualifyRequest;
import com.bidforsure.tools.lead.enums.LeadStatus;
import com.bidforsure.tools.users.models.User;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface LeadService {
    /**
     * Get all qualified leads with optional filtering.
     */
    Page<LeadListingResponseDTO> getAllLeads(LeadSearchFilterDTO filter, Pageable pageable);

    LeadItemDetailsResponseDTO getLeadItemDetails(User principal, Long leadItemId, boolean isMyLeadItem);

    /**
     * Get supplier's matched leads with optional filtering.
     */
    Page<LeadListingResponseDTO> getSupplierLeads(User user, LeadSearchFilterDTO filter, Pageable pageable);

    CreateLeadResponse createLead(User user, CreateLeadRequest request);

    CreateLeadResponse createLeadByAdmin(User principal, @Valid CreateLeadRequest request);

    /**
     * Ops list: all non-deleted leads (renter + admin-created), optional status filter.
     * Item summaries include match counters; mappings are omitted for list payload size.
     */
    Page<AdminLeadDetailsResponse> getAllLeadsForAdmin(LeadStatus status, Pageable pageable);

    /** Ops detail: lead + items + supplier mappings. */
    AdminLeadDetailsResponse getLeadAdminDetails(Long leadId);

    /** Ops: mark lead QUALIFIED and kick off initial matching. */
    MatchActionResponse qualifyLead(Long leadId);

    /** Ops: mark lead NON_QUALIFIED (stops matching). Allowed at any lifecycle stage. */
    MatchActionResponse nonQualifyLead(Long leadId, NonQualifyRequest request);

    /** Ops: update lead with create-form parity. Rematches when match-critical fields change. */
    CreateLeadResponse updateLeadByAdmin(Long leadId, @Valid CreateLeadRequest request);

    /**
     * Ops: hard-delete lead. Blocked once any supplier quote exists —
     * use non-qualify instead. Matched-only leads (no quotes) may be deleted.
     */
    void hardDeleteLeadByAdmin(Long leadId);

    /** Ops: force expand search for a lead item (hybrid rematch). */
    MatchActionResponse expandMatch(Long leadItemId);

    /** Ops: manually assign a supplier equipment (may be unverified). */
    MatchActionResponse assignSupplier(Long leadItemId, AssignSupplierRequest request);

    /** Called when a supplier quote is submitted — marks item QUOTED; does not park matching. */
    void onSupplierQuoteSubmitted(Long leadItemId);

    /** Called when ops accepts a quote — parks auto-matching for that lead item. */
    void onSupplierQuoteAccepted(Long leadItemId);
}
