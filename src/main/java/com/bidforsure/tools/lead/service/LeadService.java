package com.bidforsure.tools.lead.service;

import com.bidforsure.tools.lead.dtos.CreateLeadRequest;
import com.bidforsure.tools.lead.dtos.CreateLeadResponse;
import com.bidforsure.tools.lead.dtos.LeadItemDetailsResponseDTO;
import com.bidforsure.tools.lead.dtos.LeadListingResponseDTO;
import com.bidforsure.tools.users.models.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

public interface LeadService {
    Page<LeadListingResponseDTO> getAllLeads(Pageable pageable);

    LeadItemDetailsResponseDTO getLeadItemDetails(Long leadItemId, boolean isMyLeadItem);

    Page<LeadListingResponseDTO> getSupplierLeads(User user, Pageable pageable);

    CreateLeadResponse createLead(User user, CreateLeadRequest request);
}
