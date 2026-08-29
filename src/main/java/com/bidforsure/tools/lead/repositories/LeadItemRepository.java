package com.bidforsure.tools.lead.repositories;

import com.bidforsure.tools.lead.enums.LeadStatus;
import com.bidforsure.tools.lead.models.LeadItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;

@Repository
public interface LeadItemRepository extends JpaRepository<LeadItem, Long>, JpaSpecificationExecutor<LeadItem> {

    Page<LeadItem> findByIsDeletedFalseAndLeadLeadStatusAndLeadIsDeletedFalseOrderByCreatedDateDesc(LeadStatus leadStatus, Pageable pageable);

    Page<LeadItem> findByIsDeletedFalseOrderByCreatedDateDesc(Pageable pageable);

    Optional<LeadItem> findByLeadItemIdAndIsDeletedFalse(Long leadItemId);

    @Query("SELECT li FROM LeadItem li LEFT JOIN FETCH li.lead " +
           "WHERE li.leadItemId = :leadItemId")
    Optional<LeadItem> findByIdWithLeadEagerLoaded(@Param("leadItemId") Long leadItemId);

    @Modifying(clearAutomatically = true)
    @Query("DELETE FROM LeadItem li WHERE li.lead.leadId = :leadId")
    void deleteByLeadId(@Param("leadId") Long leadId);

    @Query("SELECT li FROM LeadItem li LEFT JOIN FETCH li.lead l " +
           "WHERE li.isDeleted = false " +
           "AND (li.matchingStopped = false OR li.matchingStopped IS NULL) " +
           "AND l.leadStatus IN :statuses " +
           "ORDER BY li.createdDate DESC")
    Page<LeadItem> findMatchEligibleItems(@Param("statuses") Collection<LeadStatus> statuses, Pageable pageable);
}
