package com.bidforsure.tools.cartCheckout.controller;

import com.bidforsure.tools.cartCheckout.models.Cart;
import com.bidforsure.tools.cartCheckout.services.CartService;
import com.bidforsure.tools.cartCheckout.services.CheckoutService;
import com.bidforsure.tools.products.services.ProductServices;
import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.utils.ResponseModel;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("cart")
@AllArgsConstructor
@Slf4j
public class CartController {

    private CartService cartService;
    private ProductServices productServices;
    private CheckoutService checkoutService;


    @PostMapping("add")
    ResponseEntity<?> addProductInCart(@RequestBody Cart cart) {

        try {
            if (cart.getUserId() < 1) return ResponseModel.error("userId should not be empty");
            if (cart.getProductId() < 1) return ResponseModel.error("ProductId should not be empty");
            if (cart.getStartDate() == null) return ResponseModel.error("Start Date should not be empty");
            if (cart.getEndDate() == null) return ResponseModel.error("End Date should not be empty");
            if (cart.getLocation() == null || cart.getLocation().isEmpty())
                return ResponseModel.error("Location should not be empty");

            cart.setCount(Math.max(cart.getCount(), 1));
            this.cartService.addToCart(cart);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return ResponseModel.created("Product add to cart");
    }

    @PostMapping("updateCount")
    ResponseEntity<?> updateProductCountInCart(@RequestBody Cart cart) {
        if (cart.getCartId() < 1) return ResponseModel.error("carId should not be empty");
        else if (cart.getCount() < 1) return ResponseModel.error("count should not be empty");
        else {
            this.cartService.updateCount(cart);
            return ResponseModel.created("count updated");
        }
    }

    @DeleteMapping("remove/{cartId}")
    ResponseEntity<?> removeCart(@PathVariable long cartId) {
        try {
            this.cartService.remove(cartId);
            return ResponseModel.success("Product removed");
        } catch (Exception e) {
            throw new RuntimeException("CartId not found");
        }
    }

    @GetMapping("list/{userId}")
    ResponseEntity<?> cartByUserId(@PathVariable long userId) {
        try {
            List<Cart> cartList = this.cartService.cartByUserId(userId);
            List<Cart> cartListWithPro = new ArrayList<>();
            for (Cart item : cartList) {
                item.setProduct(this.productServices.getById(item.getProductId()));
                cartListWithPro.add(item);
            }
            return ResponseModel.success("Carts List", cartListWithPro);
        } catch (Exception e) {
            throw new RuntimeException("CartId not found");
        }
    }
    @GetMapping("/orders")
    public ResponseEntity<?> getOrders(
        Authentication authentication,
        @RequestParam(defaultValue = "0") int start,
        @RequestParam(defaultValue = "10") int size
    ) {

        User user = (User) authentication.getPrincipal();

        return ResponseModel.success("Orders Details Fetch",
            checkoutService.getOrdersDetailsByUserId(
                user.getUserId(),
                start,
                size
            )
        );
    }

}
