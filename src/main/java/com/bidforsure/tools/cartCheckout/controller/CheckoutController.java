package com.bidforsure.tools.cartCheckout.controller;

import com.bidforsure.tools.cartCheckout.models.Cart;
import com.bidforsure.tools.cartCheckout.models.CheckoutDetails;
import com.bidforsure.tools.cartCheckout.services.CartService;
import com.bidforsure.tools.cartCheckout.services.CheckoutService;
import com.bidforsure.tools.utils.ResponseModel;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("checkout")
@AllArgsConstructor
@Slf4j
public class CheckoutController {

    private CheckoutService checkoutService;
    private CartService cartService;


    @PostMapping("create")
    public ResponseEntity<?> createCheckout(@Valid @RequestBody CheckoutDetails checkoutDetails, Principal principal) {
        if (checkoutDetails.getCartIds().isEmpty())
            return ResponseModel.error("CartId should not be empty");
        if (checkoutDetails.getPhoneNumber() == null || checkoutDetails.getPhoneNumber().isEmpty())
            return ResponseModel.error("Phone number should not be empty");
        if (checkoutDetails.getFirstName() == null || checkoutDetails.getFirstName().isEmpty())
            return ResponseModel.error("First name should not be empty");
        List<Cart> existingCart = this.cartService.getByIds(checkoutDetails.getCartIds());
        if (existingCart == null)
            return ResponseModel.error("Invalid CartId,Please check");
        List<Cart> updatedCart = new ArrayList<>();
        for (Cart cart:existingCart){
            cart.setCheckout(true);
            updatedCart.add(cart);
        }
        this.checkoutService.saveCheckout(checkoutDetails);
        this.cartService.updateAll(updatedCart);
        return ResponseModel.created("Your order has been placed successfully");
    }

    @PutMapping("update")
    public ResponseEntity<?> updateCheckout(@Valid @RequestBody CheckoutDetails checkoutDetails) {
        if (checkoutDetails.getCheckoutId() <= 0)
            return ResponseModel.error("CheckoutId is required for update");

        this.checkoutService.updateCheckout(checkoutDetails);
        return ResponseModel.success("Checkout updated successfully");
    }

    @DeleteMapping("remove/{checkoutId}")
    public ResponseEntity<?> removeCheckout(@PathVariable long checkoutId) {
        try {
            this.checkoutService.deleteCheckout(checkoutId);
            return ResponseModel.success("Checkout removed successfully");
        } catch (Exception e) {
            throw new RuntimeException("CheckoutId not found");
        }
    }

    @GetMapping("list")
    public ResponseEntity<?> listAllCheckouts(@RequestParam int start, @RequestParam int size) {
        try {

            Page<CheckoutDetails> allCheckouts = this.checkoutService.getAllCheckouts(start,size);
            return ResponseModel.success("Checkout list fetched", allCheckouts);
        } catch (Exception e) {
            throw new RuntimeException("Unable to fetch checkout list");
        }
    }

    @GetMapping("details/{checkoutId}")
    public ResponseEntity<?> getCheckoutById(@PathVariable long checkoutId) {
        try {
            CheckoutDetails checkout = this.checkoutService.getById(checkoutId);
            checkout.setCartDetails(this.cartService.getByIds(checkout.getCartIds()));
            return ResponseModel.success("Checkout fetched", checkout);
        } catch (Exception e) {
            throw new RuntimeException("CheckoutId not found");
        }
    }
}
