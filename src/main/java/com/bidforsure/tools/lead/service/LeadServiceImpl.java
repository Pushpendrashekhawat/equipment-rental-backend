package com.bidforsure.tools.lead.service;

import com.bidforsure.tools.lead.dtos.LeadItemDetailsResponseDTO;
import com.bidforsure.tools.lead.dtos.LeadListingResponseDTO;
import com.bidforsure.tools.lead.mapper.LeadDataMapper;
import com.bidforsure.tools.lead.models.LeadItem;
import com.bidforsure.tools.lead.repositories.LeadItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class LeadServiceImpl implements LeadService {

    private final LeadItemRepository leadItemRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<LeadListingResponseDTO> getAllLeads(Pageable pageable) {
        return leadItemRepository.findByIsDeletedFalseOrderByCreatedDateDesc(pageable)
            .map(LeadDataMapper::mapLeadItemToResponseDTO);
    }

    @Transactional(readOnly = true)
    @Override
    public LeadItemDetailsResponseDTO getLeadItemDetails(Long leadItemId, boolean isMyLeadItem) {
        LeadItem leadItem = leadItemRepository.findByLeadItemIdAndIsDeletedFalse(leadItemId).orElseThrow(() -> new NoSuchElementException("Lead Item Not Found with id: " + leadItemId));
        return isMyLeadItem ? LeadDataMapper.mapLeadItemDetailsToMyLeadDetailsResponseDTO(leadItem) : LeadDataMapper.mapLeadItemDetailsToResponseDTO(leadItem);
    }

}
