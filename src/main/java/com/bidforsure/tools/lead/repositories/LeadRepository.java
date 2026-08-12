package com.bidforsure.tools.lead.repositories;

import com.bidforsure.tools.lead.enums.LeadStatus;
import com.bidforsure.tools.lead.models.Lead;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LeadRepository extends JpaRepository<Lead, Long> {
    Lead findByLeadNumber(String leadNumber);

    /** Highest lead number for a given daily prefix (e.g. {@code LD-20260812-}). */
    @Query("SELECT MAX(l.leadNumber) FROM Lead l WHERE l.leadNumber LIKE CONCAT(:prefix, '%')")
    Optional<String> findMaxLeadNumberByPrefix(@Param("prefix") String prefix);

    /** Legacy: admin-created verified leads only. Prefer {@link #findByIsDeletedFalseOrderByCreatedDateDesc}. */
    Page<Lead> findByAdminCreatedTrueAndVerifiedTrueAndIsDeletedFalse(Pageable pageable);

    Page<Lead> findByIsDeletedFalseOrderByCreatedDateDesc(Pageable pageable);

    Page<Lead> findByLeadStatusAndIsDeletedFalseOrderByCreatedDateDesc(LeadStatus leadStatus, Pageable pageable);

    Optional<Lead> findByLeadIdAndIsDeletedFalse(long leadId);
}

