package com.bidforsure.tools.cartCheckout.controller;

import com.bidforsure.tools.cartCheckout.dto.AddCartItemRequest;
import com.bidforsure.tools.cartCheckout.dto.UpdateCartItemRequest;
import com.bidforsure.tools.cartCheckout.models.Cart;
import com.bidforsure.tools.cartCheckout.services.CartService;
import com.bidforsure.tools.constant.AppConstant;
import com.bidforsure.tools.utils.ResponseModel;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin
public class CartController {

    private final CartService cartService;

    /**
     * Add a product to the authenticated user's cart.
     */
    @PostMapping("/items")
    public ResponseEntity<?> addToCart(@Valid @RequestBody AddCartItemRequest request, @RequestParam(value = "Guest-Cart-Id", required = false) String guestCartId) {
        log.info("Adding product {} to cart", request.getProductId());
        Cart cart = cartService.addToCart(request, guestCartId);
        return ResponseModel.success(AppConstant.PRODUCT_ADD_TO_CART, cart);
    }

    /**
     * Update an existing cart item.
     */
    @PutMapping("/items/{cartItemId}")
    public ResponseEntity<?> updateCartItem(@PathVariable Long cartItemId, @Valid @RequestBody UpdateCartItemRequest request, @RequestParam(value = "Guest-Cart-Id", required = false) String guestCartId) {
        if (cartItemId == null || cartItemId < 1) {
            return ResponseModel.error(AppConstant.CART_ITEM_ID_REQUIRED);
        }
        log.info("Updating cart item {}", cartItemId);
        Cart cart = cartService.updateCartItem(cartItemId, request, guestCartId);
        return ResponseModel.success(AppConstant.CART_UPDATED, cart);
    }

    /**
     * Remove a specific item from the authenticated user's cart.
     */
    @DeleteMapping("/items/{cartItemId}")
    public ResponseEntity<?> removeCartItem(@PathVariable Long cartItemId, @RequestParam(value = "Guest-Cart-Id", required = false) String guestCartId) {
        if (cartItemId == null || cartItemId < 1) {
            return ResponseModel.error(AppConstant.CART_ITEM_ID_REQUIRED);
        }
        log.info("Removing cart item {}", cartItemId);
        cartService.removeCartItem(cartItemId, guestCartId);

        return ResponseModel.success(AppConstant.PRODUCT_REMOVED);
    }

    /**
     * Get the authenticated user's cart.
     */
    @PostMapping
    public ResponseEntity<?> getCart(@RequestParam(value = "Guest-Cart-Id", required = false) String guestCartId) {
        log.debug("Fetching cart for authenticated user");
        Cart cart = cartService.getCurrentUserCart(guestCartId);
        if (cart.getUser() == null) {
            return ResponseModel.success(AppConstant.GUEST_CART, cart);
        }
        return ResponseModel.success(AppConstant.CART_REGISTERED, cart);
    }

    /**
     * Clear all items from the authenticated user's cart.
     */
    @DeleteMapping("/clear")
    public ResponseEntity<?> clearCart(@RequestParam(value = "Guest-Cart-Id", required = false) String guestCartId) {
        log.info("Clearing authenticated user's cart");
        cartService.clearCart(guestCartId);
        return ResponseModel.success(AppConstant.CART_CLEARED);
    }
}
