package com.offleet.backend.lead.cart.repositories;

import com.offleet.backend.lead.cart.models.CheckoutDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CheckoutRepository extends JpaRepository<CheckoutDetails, Long> {
}