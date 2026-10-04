package com.bidforsure.tools.cartCheckout.repositories;

import com.bidforsure.tools.cartCheckout.models.Cart;
import com.bidforsure.tools.users.models.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartRepo extends JpaRepository<Cart, Long> {
    Optional<Cart> findByUserUserId(long userId);

    Optional<Cart> findByGuestCartId(String guestCartId);

    Optional<Cart> findByUser(User user);
}
