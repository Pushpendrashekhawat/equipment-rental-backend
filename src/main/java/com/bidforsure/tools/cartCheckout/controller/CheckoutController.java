package com.bidforsure.tools.cartCheckout.controller;

import com.bidforsure.tools.cartCheckout.models.CheckoutDetails;
import com.bidforsure.tools.cartCheckout.models.CheckoutDetailsToProceed;
import com.bidforsure.tools.cartCheckout.services.CartService;
import com.bidforsure.tools.cartCheckout.services.CheckoutService;
import com.bidforsure.tools.constant.AppConstant;
import com.bidforsure.tools.enquiry.models.ProductEnquiryRequest;
import com.bidforsure.tools.smsGateway.EmailService;
import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.users.services.UserService;
import com.bidforsure.tools.utils.ResponseModel;
import com.bidforsure.tools.validations.AuthUtil;
import com.bidforsure.tools.validations.CheckoutValidation;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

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

    @PostMapping("create")
    public ResponseEntity<?> createCheckout(@Valid @RequestBody CheckoutDetails checkoutDetails, Authentication auth) {

        CheckoutValidation.validateCheckoutRequest(checkoutDetails);
        Long userId = AuthUtil.getUserId();
        try {
            checkoutDetails.setUserId(userId);
            CheckoutDetails response = checkoutService.saveCheckout(checkoutDetails);
            return ResponseModel.success(AppConstant.ORDER_PLACED_SUCCESS, response);

        } catch (IllegalArgumentException e) {
            return ResponseModel.error(e.getMessage());

        } catch (Exception e) {
            log.error(AppConstant.UNABLE_TO_FETCH_CHECKOUT, e);
            return ResponseModel.error(AppConstant.SOMETHING_WRONG);
        }
    }


    @PutMapping("update")
    public ResponseEntity<?> updateCheckout(@Valid @RequestBody CheckoutDetails checkoutDetails) {
        if (checkoutDetails.getCheckoutId() <= 0) return ResponseModel.error(AppConstant.CHECKOUT_ID_REQUIRED);

        this.checkoutService.updateCheckout(checkoutDetails);
        return ResponseModel.success(AppConstant.CHECKOUT_UPDATE_SUCCESS);
    }

    @DeleteMapping("remove/{checkoutId}")
    public ResponseEntity<?> removeCheckout(@PathVariable long checkoutId) {
        try {
            this.checkoutService.deleteCheckout(checkoutId);
            return ResponseModel.success(AppConstant.CHECKOUT_REMOVED);
        } catch (Exception e) {
            throw new RuntimeException(AppConstant.CHECKOUT_ID_NOT_FOUND);
        }
    }

    @GetMapping("list")
    public ResponseEntity<?> listAllCheckouts(@RequestParam int start, @RequestParam int size) {
        try {

            Page<CheckoutDetails> allCheckouts = this.checkoutService.getAllCheckouts(start, size);
            return ResponseModel.success(AppConstant.CHECKOUT_LIST_FETCHED, allCheckouts);
        } catch (Exception e) {
            throw new RuntimeException(AppConstant.UNABLE_TO_FETCH_CHECKOUT);
        }
    }

    @GetMapping("details/{checkoutId}")
    public ResponseEntity<?> getCheckoutById(@PathVariable long checkoutId) {
        try {
            CheckoutDetails checkout = this.checkoutService.getById(checkoutId);
            checkout.setCartDetails(this.cartService.getByIds(checkout.getCartIds()));
            return ResponseModel.success(AppConstant.CHECKOUT_FETCHED, checkout);
        } catch (Exception e) {
            throw new RuntimeException(AppConstant.CHECKOUT_ID_NOT_FOUND);
        }
    }

    @GetMapping("checkoutProceedDetails/{email}")
    public ResponseEntity<?> detailsToProceedForCheckout(@PathVariable String email) {

        User user = this.userService.userByEmail(email);
        if (user == null) return ResponseModel.error(AppConstant.USER_NOT_FOUND);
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

        return ResponseModel.success(AppConstant.CHECKOUT_DETAILED, checkoutDetailsToProceed);
    }

    @PostMapping("enquiry")
    public ResponseEntity<Object> customerEnquiry(@Valid @RequestBody ProductEnquiryRequest enquiry, Authentication auth) {
        try {
            checkoutService.saveEnquiry(enquiry, auth);
            return ResponseModel.success(AppConstant.ENQUIRY_RECEIVED);
        } catch (IllegalArgumentException e) {
            return ResponseModel.error(e.getMessage());
        } catch (Exception e) {
            log.error(AppConstant.ENQUIRY_FAILED_GENERIC, enquiry, e);
            return ResponseModel.error(AppConstant.SOMETHING_WRONG);
        }
    }


    @GetMapping("/orders")
    public ResponseEntity<Object> getOrders(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        return ResponseModel.success(AppConstant.ORDER_FETCH_SUCCESS, checkoutService.getOrdersDetailsByUserId(user.getUserId()));
    }
}
