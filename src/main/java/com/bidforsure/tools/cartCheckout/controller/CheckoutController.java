package com.bidforsure.tools.cartCheckout.controller;

import com.bidforsure.tools.cartCheckout.models.Cart;
import com.bidforsure.tools.cartCheckout.models.CheckoutDetails;
import com.bidforsure.tools.cartCheckout.models.CheckoutDetailsToProceed;
import com.bidforsure.tools.cartCheckout.services.CartService;
import com.bidforsure.tools.cartCheckout.services.CheckoutService;
import com.bidforsure.tools.payments.RazorpayService;
import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.users.models.UserRole;
import com.bidforsure.tools.users.services.UserService;
import com.bidforsure.tools.utils.ResponseModel;
import com.bidforsure.tools.utils.SearchRequestModel;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping("checkout")
@AllArgsConstructor
@Slf4j
public class CheckoutController {

    private CheckoutService checkoutService;
    private CartService cartService;
    private UserService userService;
    private RazorpayService razorpayService;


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


        // Update User
        User user = this.userService.userByEmail(principal.getName());
        if (user.getEmail().contains("@guest") && !checkoutDetails.getEmail().isEmpty()) {
            user.setEmail(checkoutDetails.getEmail());
            user.setFullName(checkoutDetails.getFirstName() + (checkoutDetails.getLastName().isEmpty()? "": (" "+checkoutDetails.getLastName())));
            user.setRole(UserRole.RENTER);
        }
        if (user.getPhoneNumber().equalsIgnoreCase("9876543210")){
            user.setPhoneNumber(checkoutDetails.getPhoneNumber());
            user.setFullName(checkoutDetails.getFirstName() + (checkoutDetails.getLastName().isEmpty()? "": (" "+checkoutDetails.getLastName())));
            user.setRole(UserRole.RENTER);
        }


        if (user.getGst() == null)
            user.setGst(checkoutDetails.getGstPan());
        if (user.getGst().isEmpty())
            user.setGst(checkoutDetails.getGstPan());
        if (user.getPanCard() == null)
            user.setPanCard(checkoutDetails.getGstPan());
        if (user.getPanCard().isEmpty())
            user.setPanCard(checkoutDetails.getGstPan());
        user.setJobSiteAddress(checkoutDetails.getJobsiteAddress());
        user.setCity(checkoutDetails.getCity());
        user.setState(checkoutDetails.getState());
        user.setPinCode(checkoutDetails.getPinCode());
        this.userService.updateUser(user);

        checkoutDetails.setUserId(user.getUserId());

        CheckoutDetails savedCheckoutDetails = this.checkoutService.saveCheckout(checkoutDetails);
        this.cartService.updateAll(updatedCart);
        String url = this.razorpayService.createLink(savedCheckoutDetails, savedCheckoutDetails.isPartial()? savedCheckoutDetails.getPartialAmount() : savedCheckoutDetails.getSubTotal());
        Map<String,String> response = new HashMap<>();
        response.put("paymentLink", url);
        response.put("amount", String.valueOf(savedCheckoutDetails.isPartial()? savedCheckoutDetails.getPartialAmount() : savedCheckoutDetails.getSubTotal()));
        return ResponseModel.success("Your order has been placed successfully", response);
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
    @PostMapping("user/list")
    public ResponseEntity<?> listAllCheckoutsByUserId(@RequestBody SearchRequestModel searchRequest) {
        try {

            Page<CheckoutDetails> allCheckouts = this.checkoutService.searchCheckouts(searchRequest);
            return ResponseModel.success("Checkout list search", allCheckouts);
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

    @GetMapping("checkoutProceedDetails/{email}")
    public ResponseEntity<?> detailsToProceedForCheckout(@PathVariable String email) {

        User user = this.userService.userByEmail(email);
        if (user == null)
            return ResponseModel.error("User Not found");
        CheckoutDetailsToProceed checkoutDetailsToProceed = new CheckoutDetailsToProceed();
        checkoutDetailsToProceed.setFirstName(user.getFullName());
        checkoutDetailsToProceed.setLastName("");
        checkoutDetailsToProceed.setPhoneNumber(user.getPhoneNumber());
        checkoutDetailsToProceed.setEmail(user.getEmail());
        if (user.getGst() !=null && !user.getGst().isEmpty())
         checkoutDetailsToProceed.setGstOrPan( user.getGst());
        else if (user.getPanCard() != null && user.getPanCard().isEmpty())
            checkoutDetailsToProceed.setGstOrPan(user.getPanCard());
        else checkoutDetailsToProceed.setGstOrPan("");

        checkoutDetailsToProceed.setJobSiteAddress(user.getJobSiteAddress());
        checkoutDetailsToProceed.setTownCityAddress(user.getCity());
        checkoutDetailsToProceed.setState(user.getState());
        checkoutDetailsToProceed.setPin(user.getPinCode());

        return ResponseModel.success("Checkout Detailed for proceed ", checkoutDetailsToProceed);

    }
}
