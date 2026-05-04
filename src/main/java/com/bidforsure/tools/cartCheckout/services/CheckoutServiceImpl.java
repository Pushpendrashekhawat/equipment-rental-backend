package com.bidforsure.tools.cartCheckout.services;

import com.bidforsure.tools.cartCheckout.models.Cart;
import com.bidforsure.tools.cartCheckout.models.CheckoutDetails;
import com.bidforsure.tools.cartCheckout.repositories.CheckoutRepository;
import com.bidforsure.tools.payments.RazorpayService;
import com.bidforsure.tools.products.models.Product;
import com.bidforsure.tools.products.models.ProductEnquiry;
import com.bidforsure.tools.products.repositories.ProductRepo;
import com.bidforsure.tools.products.services.ProductServices;
import com.bidforsure.tools.smsGateway.EmailService;
import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.users.models.UserRole;
import com.bidforsure.tools.users.services.UserService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.*;

@Service
@AllArgsConstructor
@Slf4j
public class CheckoutServiceImpl implements CheckoutService {

    private final CheckoutRepository checkoutRepository;
    private CartService cartService;
    private UserService userService;
    private RazorpayService razorpayService;
    private EmailService emailService;
    private ProductRepo productRepo;
    private ProductServices productServices;
    private final TransactionTemplate transactionTemplate;

    private static final String PAN_REGEX = "^[A-Z]{5}[0-9]{4}[A-Z]$";
    private static final String GST_REGEX = "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$";

    @Override
    public CheckoutDetails saveCheckout(CheckoutDetails checkoutDetails) {
        CheckoutProcessingResult processingResult = transactionTemplate.execute(
                status -> prepareCheckoutTransaction(checkoutDetails)
        );
        if (processingResult == null) {
            throw new IllegalStateException("Unable to prepare checkout");
        }
        CheckoutDetails saved = processingResult.saved();
        List<String> productNames = processingResult.productNames();
        double amount = saved.isPartial() ? saved.getPartialAmount() : saved.getSubTotal();
        String paymentLink = razorpayService.createLink(saved, amount);
        saved.setBankPaymentLink(paymentLink);
        saved.setTotalAmountPay(amount);

        Map<String, Object> mailData = new HashMap<>();
        mailData.put("checkout", saved);
        mailData.put("productNames", productNames);
        emailService.sendMail(
                emailService.getSalesEmail().trim(),
                "New Checkout Submitted - " + saved.getPhoneNumber(),
                "order-create-notification",
                mailData,
                null
        );
        return saved;
    }

    private CheckoutProcessingResult prepareCheckoutTransaction(CheckoutDetails checkoutDetails) {
        if (checkoutDetails.getCartIds() == null || checkoutDetails.getCartIds().isEmpty())
            throw new IllegalArgumentException("CartId should not be empty");

        if (checkoutDetails.getPhoneNumber() == null || checkoutDetails.getPhoneNumber().isBlank())
            throw new IllegalArgumentException("Phone number should not be empty");

        if (checkoutDetails.getFirstName() == null || checkoutDetails.getFirstName().isBlank())
            throw new IllegalArgumentException("First name should not be empty");

        if (checkoutDetails.getJobsiteAddress() == null || checkoutDetails.getJobsiteAddress().isBlank())
            throw new IllegalArgumentException("Job site address should not be empty");

        if (checkoutDetails.getCity() == null || checkoutDetails.getCity().isBlank())
            throw new IllegalArgumentException("City/Town should not be empty");

        if (checkoutDetails.getState() == null || checkoutDetails.getState().isBlank())
            throw new IllegalArgumentException("State should not be empty");

        if (checkoutDetails.getPinCode() == null || checkoutDetails.getPinCode().isBlank())
            throw new IllegalArgumentException("Pincode should not be empty");

        List<Cart> carts = cartService.getByIds(checkoutDetails.getCartIds());
        if (carts == null || carts.isEmpty()) throw new IllegalArgumentException("Invalid CartId");
        carts.forEach(cart -> cart.setCheckout(true));
        List<String> productNames = new ArrayList<>();

        for (Cart cart : carts) {
            productRepo.findById(cart.getProductId()).ifPresent(product -> productNames.add(product.getName()));
        }
        checkoutDetails.setCartDetails(carts);
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if (user == null) {
            throw new IllegalArgumentException("User session expired or not logged in");
        }
        checkoutDetails.setPhoneNumber(checkoutDetails.getPhoneNumber());
        String fullName = checkoutDetails.getFirstName() + (checkoutDetails.getLastName() != null && !checkoutDetails.getLastName().isBlank() ? " " + checkoutDetails.getLastName() : "");
        user.setFullName(fullName);
        user.setRole(UserRole.RENTER);
        if (user.getEmail() != null && user.getEmail().contains("@guest") && checkoutDetails.getEmail() != null && !checkoutDetails.getEmail().isBlank()) {
            user.setEmail(checkoutDetails.getEmail());
        }
        String taxId = checkoutDetails.getGstPan();
        if (taxId == null || taxId.isBlank()) throw new IllegalArgumentException("PAN or GST is required");
        taxId = taxId.trim().toUpperCase();
        if (taxId.matches(PAN_REGEX)) {
            user.setPanCard(taxId);
            user.setGst(null);
        } else if (taxId.matches(GST_REGEX)) {
            user.setGst(taxId);
            user.setPanCard(null);
        } else {
            throw new IllegalArgumentException("Invalid PAN or GST format");
        }
        user.setJobSiteAddress(checkoutDetails.getJobsiteAddress());
        user.setCity(checkoutDetails.getCity());
        user.setState(checkoutDetails.getState());
        user.setPinCode(checkoutDetails.getPinCode());
        userService.updateUser(user);
        CheckoutDetails saved = checkoutRepository.save(checkoutDetails);
        cartService.updateAll(carts);
        return new CheckoutProcessingResult(saved, productNames);
    }


    @Override
    public void updateCheckout(CheckoutDetails details) {
        log.info("Updating checkout with ID: {}", details.getCheckoutId());
        if (!checkoutRepository.existsById(details.getCheckoutId())) {
            throw new RuntimeException("Checkout not found with ID: " + details.getCheckoutId());
        }
        checkoutRepository.save(details);
    }

    @Override
    public void deleteCheckout(long checkoutId) {
        log.info("Deleting checkout with ID: {}", checkoutId);
        if (!checkoutRepository.existsById(checkoutId)) {
            throw new RuntimeException("Checkout not found with ID: " + checkoutId);
        }
        checkoutRepository.deleteById(checkoutId);
    }

    @Override
    public Page<CheckoutDetails> getAllCheckouts(int start, int size) {
        log.info("Fetching all checkouts");
        Pageable pageable = PageRequest.of(start, size);
        return checkoutRepository.findAll(pageable);
    }

    @Override
    public CheckoutDetails getById(long checkoutId) {
        log.info("Fetching checkout by ID: {}", checkoutId);
        Optional<CheckoutDetails> optional = checkoutRepository.findById(checkoutId);
        return optional.orElseThrow(() -> new RuntimeException("Checkout not found with ID: " + checkoutId));
    }

    @Override
    public CheckoutDetails saveEnquiry(CheckoutDetails checkoutDetails, ProductEnquiry enquiry) {
        if (enquiry.getFirstName() == null || enquiry.getFirstName().isBlank())
            throw new IllegalArgumentException("First name is required.");
        if (enquiry.getPhoneNumber() == null || enquiry.getPhoneNumber().isBlank())
            throw new IllegalArgumentException("Phone number cannot be empty");
        checkoutDetails.setFirstName(enquiry.getFirstName());
        checkoutDetails.setEmail(enquiry.getEmail());
        checkoutDetails.setPhoneNumber(enquiry.getPhoneNumber());
        checkoutDetails.setCity(enquiry.getCity());
        checkoutDetails.setDuration(enquiry.getRentalPeriod());
        checkoutDetails.setCheckoutStatus("New Inquiry");
        Product product = productServices.getById(enquiry.getProductId());
        CheckoutDetails savedResponse = checkoutRepository.save(checkoutDetails);
// Email service
        Map<String, Object> mailData = new HashMap<>();
        mailData.put("checkout", savedResponse);
        mailData.put("product", product != null ? product : "Equipment");
        emailService.sendMail(emailService.getSalesEmail().trim(), "New Enquiry - " + savedResponse.getPhoneNumber(), "product-enquiry", mailData, null);

        return savedResponse;
    }

    private record CheckoutProcessingResult(CheckoutDetails saved, List<String> productNames) {}
}
