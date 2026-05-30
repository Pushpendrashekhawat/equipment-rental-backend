package com.bidforsure.tools.lead.service;

import com.bidforsure.tools.lead.dtos.LeadItemDetailsResponseDTO;
import com.bidforsure.tools.lead.dtos.LeadListingResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

public interface LeadService {
    Page<LeadListingResponseDTO> getAllLeads(Pageable pageable);

    LeadItemDetailsResponseDTO getLeadItemDetails(Long leadItemId, boolean isMyLeadItem);
}
