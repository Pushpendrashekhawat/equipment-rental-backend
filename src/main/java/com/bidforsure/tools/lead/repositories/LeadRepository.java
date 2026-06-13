package com.bidforsure.tools.lead.repositories;

import com.bidforsure.tools.lead.models.Lead;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface LeadRepository extends JpaRepository<Lead, Long> {
    Lead findByLeadNumber(String leadNumber);
}

