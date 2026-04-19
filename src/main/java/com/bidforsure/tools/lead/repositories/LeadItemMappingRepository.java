package com.bidforsure.tools.lead.repositories;

import com.bidforsure.tools.lead.models.LeadItemMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LeadItemMappingRepository extends JpaRepository<LeadItemMapping, Long> {
}

