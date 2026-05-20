package com.bidforsure.tools.cartCheckout.repositories;

import com.bidforsure.tools.cartCheckout.models.CheckoutDetails;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CheckoutRepository extends JpaRepository<CheckoutDetails, Long> {
    List<CheckoutDetails> findByUserId(
        Long userId);
}
