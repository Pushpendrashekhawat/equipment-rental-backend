package com.bidforsure.tools.lead.repositories;

import com.bidforsure.tools.lead.enums.LeadStatus;
import com.bidforsure.tools.lead.models.LeadItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LeadItemRepository extends JpaRepository<LeadItem, Long> {

    Page<LeadItem> findByIsDeletedFalseAndLeadLeadStatusAndLeadIsDeletedFalseOrderByCreatedDateDesc(LeadStatus leadStatus, Pageable pageable);
    Optional<LeadItem> findByLeadItemIdAndIsDeletedFalse(Long leadItemId);
}

