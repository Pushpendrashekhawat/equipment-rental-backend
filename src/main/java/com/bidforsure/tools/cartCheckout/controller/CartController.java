package com.bidforsure.tools.cartCheckout.controller;

import com.bidforsure.tools.cartCheckout.models.Cart;
import com.bidforsure.tools.cartCheckout.services.CartService;
import com.bidforsure.tools.cartCheckout.services.CheckoutService;
import com.bidforsure.tools.constant.AppConstant;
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
            if (cart.getUserId() < 1) return ResponseModel.error(AppConstant.USER_ID_REQUIRED);
            if (cart.getProductId() < 1) return ResponseModel.error(AppConstant.PRODUCT_ID_REQUIRED);
            if (cart.getStartDate() == null) return ResponseModel.error(AppConstant.START_DATE_REQUIRED);
            if (cart.getEndDate() == null) return ResponseModel.error(AppConstant.END_DATE_REQUIRED);
            if (cart.getLocation() == null || cart.getLocation().isEmpty())
                return ResponseModel.error(AppConstant.LOCATION_REQUIRED);

            cart.setCount(Math.max(cart.getCount(), 1));
            this.cartService.addToCart(cart);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return ResponseModel.created(AppConstant.PRODUCT_ADD_TO_CART);
    }

    @PostMapping("updateCount")
    ResponseEntity<?> updateProductCountInCart(@RequestBody Cart cart) {
        if (cart.getCartId() < 1) return ResponseModel.error(AppConstant.CART_ID_REQUIRED);
        else if (cart.getCount() < 1) return ResponseModel.error(AppConstant.COUNT_REQUIRED);
        else {
            this.cartService.updateCount(cart);
            return ResponseModel.created(AppConstant.COUNT_UPDATED);
        }
    }

    @DeleteMapping("remove/{cartId}")
    ResponseEntity<?> removeCart(@PathVariable long cartId) {
        try {
            this.cartService.remove(cartId);
            return ResponseModel.success(AppConstant.PRODUCT_REMOVED);
        } catch (Exception e) {
            throw new RuntimeException(AppConstant.CART_ID_NOT_FOUND);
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
            return ResponseModel.success(AppConstant.CARTS_LIST, cartListWithPro);
        } catch (Exception e) {
            throw new RuntimeException(AppConstant.CART_ID_NOT_FOUND);
        }
    }


}
