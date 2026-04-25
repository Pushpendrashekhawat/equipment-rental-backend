package com.bidforsure.tools.cartCheckout.controller;

import com.bidforsure.tools.cartCheckout.models.CheckoutDetails;
import com.bidforsure.tools.cartCheckout.models.CheckoutDetailsToProceed;
import com.bidforsure.tools.cartCheckout.services.CartService;
import com.bidforsure.tools.cartCheckout.services.CheckoutService;
import com.bidforsure.tools.products.models.ProductEnquiry;
import com.bidforsure.tools.products.services.ProductServices;
import com.bidforsure.tools.smsGateway.EmailService;
import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.users.services.UserService;
import com.bidforsure.tools.utils.ResponseModel;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.HashMap;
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
    private EmailService emailService;

    private static final String PAN_REGEX = "^[A-Z]{5}[0-9]{4}[A-Z]$";
    private static final String GST_REGEX = "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$";


    @PostMapping("create")
    public ResponseEntity<?> createCheckout(@Valid @RequestBody CheckoutDetails checkoutDetails, Principal principal) {

        String email = principal.getName();
        User user = (User) userService.userByEmail(email);
        Long currentUserId = user.getUserId();
        try {
            checkoutDetails.setUserId(currentUserId);
            CheckoutDetails response = checkoutService.saveCheckout(checkoutDetails);
            return ResponseModel.success("Your order has been placed successfully", response);

        } catch (IllegalArgumentException e) {
            return ResponseModel.error(e.getMessage());

        } catch (Exception e) {
            log.error("Checkout failed", e);
            return ResponseModel.error("Something went wrong. Please try again.");
        }
    }


    @PutMapping("update")
    public ResponseEntity<?> updateCheckout(@Valid @RequestBody CheckoutDetails checkoutDetails) {
        if (checkoutDetails.getCheckoutId() <= 0) return ResponseModel.error("CheckoutId is required for update");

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

            Page<CheckoutDetails> allCheckouts = this.checkoutService.getAllCheckouts(start, size);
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

    @GetMapping("checkoutProceedDetails/{email}")
    public ResponseEntity<?> detailsToProceedForCheckout(@PathVariable String email) {

        User user = this.userService.userByEmail(email);
        if (user == null) return ResponseModel.error("User Not found");
        CheckoutDetailsToProceed checkoutDetailsToProceed = new CheckoutDetailsToProceed();
        checkoutDetailsToProceed.setFirstName(user.getFullName());
        checkoutDetailsToProceed.setLastName("");
        checkoutDetailsToProceed.setPhoneNumber(user.getPhoneNumber());
        checkoutDetailsToProceed.setEmail(user.getEmail());
        if (user.getGst() != null && !user.getGst().isEmpty()) checkoutDetailsToProceed.setGstOrPan(user.getGst());
        else if (user.getPanCard() != null && user.getPanCard().isEmpty())
            checkoutDetailsToProceed.setGstOrPan(user.getPanCard());
        else checkoutDetailsToProceed.setGstOrPan("");

        checkoutDetailsToProceed.setJobSiteAddress(user.getJobSiteAddress());
        checkoutDetailsToProceed.setTownCityAddress(user.getCity());
        checkoutDetailsToProceed.setState(user.getState());
        checkoutDetailsToProceed.setPin(user.getPinCode());

        return ResponseModel.success("Checkout Detailed for proceed ", checkoutDetailsToProceed);
    }
    @PostMapping("enquiry")
    public ResponseEntity<?> customerEnquiry(@Valid @RequestBody ProductEnquiry enquiry, Principal principal) {
        Long currentUserId = null;
        if (principal != null) {
            User user = (User) userService.loadUserByUsername(principal.getName());
            currentUserId = user != null ? user.getUserId() : null;
        }
        try {
            CheckoutDetails checkoutDetails = new CheckoutDetails();
            checkoutDetails.setUserId(currentUserId);
            CheckoutDetails response = checkoutService.saveEnquiry(checkoutDetails, enquiry);
            return ResponseModel.success("Your enquiry has been received.");
        }catch (Exception e) {
            log.error("Enquiry failed", e);
            if (e instanceof IllegalArgumentException) {
                return ResponseModel.error(e.getMessage());
            }
            return ResponseModel.error("Something went wrong. Please try again.");
        }
    }
}
