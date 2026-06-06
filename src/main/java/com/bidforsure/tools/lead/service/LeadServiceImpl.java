package com.bidforsure.tools.lead.service;

import com.bidforsure.tools.lead.dtos.LeadItemDetailsResponseDTO;
import com.bidforsure.tools.lead.dtos.LeadListingResponseDTO;
import com.bidforsure.tools.lead.mapper.LeadDataMapper;
import com.bidforsure.tools.lead.models.LeadItem;
import com.bidforsure.tools.lead.models.LeadItemMapping;
import com.bidforsure.tools.lead.repositories.LeadItemMappingRepository;
import com.bidforsure.tools.lead.repositories.LeadItemRepository;
import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.supplier.repositories.SupplierRepository;
import com.bidforsure.tools.users.models.User;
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
    private final LeadItemMappingRepository leadItemMappingRepository;
    private final SupplierRepository supplierRepository;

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

    @Override
    @Transactional(readOnly = true)
    public Page<LeadListingResponseDTO> getSupplierLeads(User user, Pageable pageable) {
        Supplier supplier = supplierRepository.findByUser(user).orElseThrow(() -> new RuntimeException("Supplier not found"));
        return leadItemMappingRepository.findBySupplierEquipment_Supplier(supplier, pageable)
            .map(LeadItemMapping::getLeadItem)
            .map(LeadDataMapper::mapLeadItemToResponseDTO);
    }

}
