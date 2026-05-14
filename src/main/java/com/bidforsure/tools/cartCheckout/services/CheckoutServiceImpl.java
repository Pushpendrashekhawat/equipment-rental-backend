package com.bidforsure.tools.cartCheckout.services;

import com.bidforsure.tools.cartCheckout.Mapper.OrderMapper;
import com.bidforsure.tools.cartCheckout.models.Cart;
import com.bidforsure.tools.cartCheckout.models.CheckoutDetails;
import com.bidforsure.tools.cartCheckout.models.OrderResponseDto;
import com.bidforsure.tools.cartCheckout.repositories.CheckoutRepository;
import com.bidforsure.tools.constant.AppConstant;
import com.bidforsure.tools.payments.RazorpayService;
import com.bidforsure.tools.products.models.Product;
import com.bidforsure.tools.products.models.ProductEnquiry;
import com.bidforsure.tools.products.repositories.ProductRepo;
import com.bidforsure.tools.products.services.ProductServices;
import com.bidforsure.tools.smsGateway.EmailService;
import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.users.models.UserRole;
import com.bidforsure.tools.users.repositories.UserRepo;
import com.bidforsure.tools.users.services.UserService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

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
    private UserRepo userRepo;
    private OrderMapper orderMapper;


    @Transactional
    @Override
    public CheckoutDetails saveCheckout(CheckoutDetails checkoutDetails) {

        if (checkoutDetails.getCartIds() == null || checkoutDetails.getCartIds().isEmpty()) {
            throw new IllegalArgumentException(AppConstant.CART_ID_REQUIRED);
        }
        if (checkoutDetails.getPhoneNumber() == null || checkoutDetails.getPhoneNumber().isBlank()) {
            throw new IllegalArgumentException(AppConstant.PHONE_NUMBER_REQUIRED);
        }
        if (checkoutDetails.getFirstName() == null || checkoutDetails.getFirstName().isBlank()) {
            throw new IllegalArgumentException(AppConstant.FIRST_NAME_REQUIRED);
        }
        if (checkoutDetails.getJobsiteAddress() == null || checkoutDetails.getJobsiteAddress().isBlank()) {
            throw new IllegalArgumentException(AppConstant.JOBSITE_ADDRESS_REQUIRED);
        }
        if (checkoutDetails.getCity() == null || checkoutDetails.getCity().isBlank()) {
            throw new IllegalArgumentException(AppConstant.CITY_REQUIRED);
        }
        if (checkoutDetails.getState() == null || checkoutDetails.getState().isBlank()) {
            throw new IllegalArgumentException(AppConstant.STATE_REQUIRED);
        }
        if (checkoutDetails.getPinCode() == null || checkoutDetails.getPinCode().isBlank()) {
            throw new IllegalArgumentException(AppConstant.PINCODE_REQUIRED);
        }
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
        if (taxId.matches(AppConstant.PAN_REGEX)) {
            user.setPanCard(taxId);
            user.setGst(null);
        } else if (taxId.matches(AppConstant.GST_REGEX)) {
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
        double amount = saved.isPartial() ? saved.getPartialAmount() : saved.getSubTotal();
        String paymentLink = razorpayService.createLink(saved, amount);
        saved.setBankPaymentLink(paymentLink);
        saved.setTotalAmountPay(amount);
        Map<String, Object> mailData = new HashMap<>();
        mailData.put("checkout", saved);
        mailData.put("productNames", productNames);
        emailService.sendMail(emailService.getSalesEmail().trim(), "New Checkout Submitted - " + saved.getPhoneNumber(), "order-create-notification", mailData, null);
        return saved;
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
    public CheckoutDetails saveEnquiry(ProductEnquiry enquiry, Authentication authentication) {

        validateEnquiry(enquiry);

        CheckoutDetails checkoutDetails = new CheckoutDetails();

        if (authentication != null && authentication.isAuthenticated() && authentication.getPrincipal() instanceof User user) {

            checkoutDetails.setUserId(user.getUserId());

        } else {

            checkoutDetails.setUserId(0L);
        }

        Cart enquiryCart = new Cart();
        enquiryCart.setProductId(enquiry.getProductId());
        enquiryCart.setUserId(checkoutDetails.getUserId());
        enquiryCart.setCount(1);
        enquiryCart.setLocation(enquiry.getCity());
        enquiryCart.setStartDate(null);
        enquiryCart.setEndDate(null);
        Cart savedCart = cartService.saveCart(enquiryCart);
        checkoutDetails.setOrderId("Enquiry" + checkoutDetails.getCheckoutId());
        checkoutDetails.setCartIds(Collections.singletonList(savedCart.getCartId()));
        checkoutDetails.setFirstName(enquiry.getFirstName());
        checkoutDetails.setEmail(enquiry.getEmail());
        checkoutDetails.setPhoneNumber(enquiry.getPhoneNumber());
        checkoutDetails.setCity(enquiry.getCity());
        checkoutDetails.setDuration(enquiry.getRentalPeriod());
        checkoutDetails.setCheckoutStatus("New Inquiry");

        Product product = productServices.getById(enquiry.getProductId());

        CheckoutDetails savedResponse = checkoutRepository.save(checkoutDetails);

        Map<String, Object> mailData = new HashMap<>();

        mailData.put("checkout", savedResponse);
        mailData.put("product", product != null ? product : "Equipment");

        emailService.sendMail(emailService.getSalesEmail().trim(), "New Enquiry - " + savedResponse.getPhoneNumber(), "product-enquiry", mailData, null);

        return savedResponse;
    }


    @Override
    public Page<OrderResponseDto> getOrdersDetailsByUserId(
        Long userId,
        int page,
        int size
    ) {

        Pageable pageable = PageRequest.of(
            page,
            size,
            Sort.by("checkoutId").descending()
        );

        Page<CheckoutDetails> checkoutPage =
            checkoutRepository.findByUserId(
                userId,
                pageable
            );

        return checkoutPage.map(checkout -> {

            List<Cart> carts =
                getCarts(checkout);

            Map<Long, Product> productMap =
                getProductMap(carts);

            return orderMapper.toOrderResponse(
                checkout,
                carts,
                productMap
            );
        });
    }

    private List<Cart> getCarts(
        CheckoutDetails checkout
    ) {

        if (checkout.getCartIds() == null
            || checkout.getCartIds().isEmpty()) {

            return Collections.emptyList();
        }

        return cartService.getByIds(
            checkout.getCartIds()
        );
    }

    private Map<Long, Product> getProductMap(
        List<Cart> carts
    ) {

        if (carts.isEmpty()) {
            return Collections.emptyMap();
        }

        List<Long> productIds = carts.stream()
            .map(Cart::getProductId)
            .distinct()
            .toList();

        return productRepo.findAllById(productIds)
            .stream()
            .collect(Collectors.toMap(
                Product::getId,
                product -> product
            ));
    }


    private void validateEnquiry(ProductEnquiry enquiry) {

        if (enquiry.getFirstName() == null || enquiry.getFirstName().isBlank()) {

            throw new IllegalArgumentException(AppConstant.FIRST_NAME_REQUIRED);
        }

        if (enquiry.getPhoneNumber() == null || enquiry.getPhoneNumber().isBlank()) {

            throw new IllegalArgumentException(AppConstant.PHONE_NUMBER_REQUIRED);
        }
    }
}
