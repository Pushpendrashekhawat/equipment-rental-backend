package com.bidforsure.tools.lead.repositories;

import com.bidforsure.tools.lead.models.LeadPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LeadPaymentRepository extends JpaRepository<LeadPayment, Long> {
}
