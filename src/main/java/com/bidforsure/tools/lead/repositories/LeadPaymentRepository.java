package com.bidforsure.tools.lead.repositories;

import com.bidforsure.tools.lead.models.LeadPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface LeadPaymentRepository extends JpaRepository<LeadPayment, Long> {

    @Modifying(clearAutomatically = true)
    @Query("DELETE FROM LeadPayment p WHERE p.lead.leadId = :leadId")
    void deleteByLeadId(@Param("leadId") Long leadId);
}
