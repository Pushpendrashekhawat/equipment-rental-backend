package com.bidforsure.tools.lead.repositories;

import com.bidforsure.tools.lead.models.LeadItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LeadItemRepository extends JpaRepository<LeadItem, Long> {
}

