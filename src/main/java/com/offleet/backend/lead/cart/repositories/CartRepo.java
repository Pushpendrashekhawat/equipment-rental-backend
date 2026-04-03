package com.offleet.backend.lead.cart.repositories;

import com.offleet.backend.lead.cart.models.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CartRepo extends JpaRepository<Cart, Long> {
    List<Cart> findAllByUserId(long userId);

    List<Cart> findAllByUserIdAndIsCheckout(long userId, boolean b);
}
