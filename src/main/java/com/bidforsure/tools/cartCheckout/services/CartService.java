package com.bidforsure.tools.cartCheckout.services;

import com.bidforsure.tools.cartCheckout.dto.AddCartItemRequest;
import com.bidforsure.tools.cartCheckout.dto.UpdateCartItemRequest;
import com.bidforsure.tools.cartCheckout.models.Cart;
import org.springframework.transaction.annotation.Transactional;

public interface CartService {

    Cart addToCart(AddCartItemRequest request, String guestCartId);

    Cart updateCartItem(Long cartItemId, UpdateCartItemRequest request, String guestCartId);

    void removeCartItem(Long cartItemId, String guestCartId);

    Cart getCurrentUserCart(String guestCartId);

    void clearCart(String guestCartId);

    @Transactional
    void clearCart(Cart cart);
}
