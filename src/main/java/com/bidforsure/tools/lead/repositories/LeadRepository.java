package com.bidforsure.tools.lead.repositories;

import com.bidforsure.tools.lead.models.Lead;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LeadRepository extends JpaRepository<Lead, Long> {
    Lead findByLeadNumber(String leadNumber);
    Page<Lead> findByAdminCreatedTrueAndVerifiedTrueAndIsDeletedFalse(Pageable pageable);
}

