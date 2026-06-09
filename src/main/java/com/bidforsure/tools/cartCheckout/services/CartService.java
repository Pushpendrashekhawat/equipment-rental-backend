package com.bidforsure.tools.cartCheckout.services;

import com.bidforsure.tools.cartCheckout.models.Cart;

import java.util.List;

public interface CartService {
    void addToCart(Cart cart);

    void updateCount(Cart cart);

    void remove(long cartId);

    List<Cart> cartByUserId(long userId);

    void updateCart(Cart existingCart);

    Cart getById(long cartId);

    List<Cart> getByIds(List<Long> cartIds);

    void updateAll(List<Cart> updatedCart);

    Cart saveCart(Cart cart);
}
