package com.bidforsure.tools.cartCheckout.services;

import com.bidforsure.tools.cartCheckout.models.Cart;
import com.bidforsure.tools.cartCheckout.repositories.CartRepo;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class CartServiceImpl implements CartService {
    private CartRepo cartRepo;

    @Override
    public void addToCart(Cart cart) {
        this.cartRepo.save(cart);
    }

    @Override
    public void updateCount(Cart cart) {
        Cart existingCart = this.cartRepo.findById(cart.getCartId()).orElse(null);
        if (existingCart == null)
            throw new RuntimeException("cart not found");

        existingCart.setCount(cart.getCount());
        this.cartRepo.save(existingCart);
    }

    @Override
    public void remove(long cartId) {
        this.cartRepo.deleteById(cartId);
    }

    @Override
    public List<Cart> cartByUserId(long userId) {
        return this.cartRepo.findAllByUserIdAndIsCheckout(userId, false);
    }

    @Override
    public void updateCart(Cart existingCart) {
        this.cartRepo.save(existingCart);
    }

    @Override
    public Cart getById(long cartId) {
        return this.cartRepo.findById(cartId).orElse(null);
    }

    @Override
    public List<Cart> getByIds(List<Long> cartIds) {
        return this.cartRepo.findAllById(cartIds);
    }

    @Override
    public void updateAll(List<Cart> updatedCart) {
        this.cartRepo.saveAll(updatedCart);
    }

    @Override
    public Cart saveCart(Cart cart) {
        return this.cartRepo.save(cart);
    }
}
