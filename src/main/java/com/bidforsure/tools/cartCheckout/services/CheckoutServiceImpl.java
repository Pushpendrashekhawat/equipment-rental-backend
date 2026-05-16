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
import com.bidforsure.tools.validations.AuthUtil;
import com.bidforsure.tools.validations.CheckoutValidation;
import com.bidforsure.tools.validations.EnquiryValidation;
import com.bidforsure.tools.validations.ValidationUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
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
        CheckoutValidation.validateCheckoutRequest(checkoutDetails);
        List<Cart> carts = cartService.getByIds(checkoutDetails.getCartIds());
        ValidationUtil.requireTrue(carts != null && !carts.isEmpty(), AppConstant.INVALID_CART_ID);
        carts.forEach(cart -> cart.setCheckout(true));
        List<String> productNames = new ArrayList<>();
        for (Cart cart : carts) {
            productRepo.findById(cart.getProductId()).ifPresent(product -> productNames.add(product.getName()));
        }
        checkoutDetails.setCartDetails(carts);
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        ValidationUtil.requireNotNull(user, AppConstant.USER_SESSION_EXPIRED);
        updateUserDetails(user, checkoutDetails);
        userService.updateUser(user);
        CheckoutDetails saved = checkoutRepository.save(checkoutDetails);
        cartService.updateAll(carts);
        double amount = saved.isPartial() ? saved.getPartialAmount() : saved.getSubTotal();
        String paymentLink = razorpayService.createLink(saved, amount);
        saved.setBankPaymentLink(paymentLink);
        saved.setTotalAmountPay(amount);
        Map<String, Object> mailData = new HashMap<>();
        mailData.put(AppConstant.CHECKOUT, saved);
        mailData.put( AppConstant.PRODUCT_NAMES, productNames);
        emailService.sendMail(emailService.getSalesEmail().trim(), AppConstant.NEW_CHECKOUT_SUBMITTED  + saved.getPhoneNumber(), "order-create-notification", mailData, null);

        return saved;
    }


    @Override
    public void updateCheckout(CheckoutDetails details) {
        log.info(AppConstant.CHECKOUT_UPDATE_SUCCESS, details.getCheckoutId());
        if (!checkoutRepository.existsById(details.getCheckoutId())) {
            throw new RuntimeException(AppConstant.CHECKOUT_ID_NOT_FOUND + details.getCheckoutId());
        }
        checkoutRepository.save(details);
    }

    @Override
    public void deleteCheckout(long checkoutId) {
        log.info(AppConstant.CHECKOUT_DELETE_SUCCESS, checkoutId);
        if (!checkoutRepository.existsById(checkoutId)) {
            throw new RuntimeException(AppConstant.CHECKOUT_ID_NOT_FOUND + checkoutId);
        }
        checkoutRepository.deleteById(checkoutId);
    }

    @Override
    public Page<CheckoutDetails> getAllCheckouts(int start, int size) {
        log.info(AppConstant.FETCH_ALL_CHECKOUT);
        Pageable pageable = PageRequest.of(start, size);
        return checkoutRepository.findAll(pageable);
    }

    @Override
    public CheckoutDetails getById(long checkoutId) {
        log.info(AppConstant.CHECKOUT_GET_BY_ID, checkoutId);
        Optional<CheckoutDetails> optional = checkoutRepository.findById(checkoutId);
        return optional.orElseThrow(() -> new RuntimeException(AppConstant.CHECKOUT_ID_NOT_FOUND + checkoutId));
    }

    @Override
    @Transactional
    public CheckoutDetails saveEnquiry(
        ProductEnquiry enquiry
    ) {
        EnquiryValidation.validate(enquiry);
        Long userId = AuthUtil.getUserIdOrGuest();
        Cart savedCart = createEnquiryCart(
            enquiry,
            userId
        );
        CheckoutDetails checkout =
            buildCheckoutDetails(
                enquiry,
                userId,
                savedCart
            );
        CheckoutDetails savedCheckout =
            checkoutRepository.save(checkout);
        savedCheckout.setOrderId(
            AppConstant.ENQUIRY +
                savedCheckout.getCheckoutId()
        );
        savedCheckout =
            checkoutRepository.save(savedCheckout);
        Product product =
            productServices.getById(
                enquiry.getProductId()
            );
        sendEnquiryMail(
            savedCheckout,
            product
        );
        return savedCheckout;
    }

    @Override
    public Page<OrderResponseDto> getOrdersDetailsByUserId(Long userId, int start, int size) {
        Pageable pageable = PageRequest.of(start, size, Sort.by("checkoutId").descending());
        Page<CheckoutDetails> checkoutPage = checkoutRepository.findByUserId(userId, pageable);
        List<CheckoutDetails> checkouts = checkoutPage.getContent();
        if (checkouts.isEmpty()) {
            return new PageImpl<>(Collections.emptyList(), pageable, checkoutPage.getTotalElements());
        }
        List<Long> cartIds = checkouts.stream().flatMap(checkout -> checkout.getCartIds().stream()).distinct().toList();
        List<Cart> carts = cartService.getByIds(cartIds);
        Map<Long, Cart> cartMap = carts.stream().collect(Collectors.toMap(Cart::getCartId, cart -> cart));
        List<Long> productIds = carts.stream().map(Cart::getProductId).distinct().toList();
        Map<Long, Product> productMap = productRepo.findAllById(productIds).stream().collect(Collectors.toMap(Product::getId, product -> product));
        List<OrderResponseDto> responseList = checkouts.stream().map(checkout -> {
            List<Cart> checkoutCarts = checkout.getCartIds().stream().map(cartMap::get).filter(Objects::nonNull).toList();
            return orderMapper.toOrderResponse(checkout, checkoutCarts, productMap);
        }).toList();
        return new PageImpl<>(responseList, pageable, checkoutPage.getTotalElements());
    }


    private void validateEnquiry(ProductEnquiry enquiry) {
        if (enquiry.getFirstName() == null || enquiry.getFirstName().isBlank()) {
            throw new IllegalArgumentException(AppConstant.FIRST_NAME_REQUIRED);
        }
        if (enquiry.getPhoneNumber() == null || enquiry.getPhoneNumber().isBlank()) {
            throw new IllegalArgumentException(AppConstant.PHONE_NUMBER_REQUIRED);
        }
    }

    private void updateUserDetails(User user, CheckoutDetails checkoutDetails) {

        String fullName = checkoutDetails.getFirstName();

        if (checkoutDetails.getLastName() != null && !checkoutDetails.getLastName().isBlank()) {
            fullName += " " + checkoutDetails.getLastName();
        }
        user.setFullName(fullName);
        user.setRole(UserRole.RENTER);
        if (user.getEmail() != null && user.getEmail().contains("@guest") && checkoutDetails.getEmail() != null && !checkoutDetails.getEmail().isBlank()) {
            user.setEmail(checkoutDetails.getEmail());
        }
        String taxId = checkoutDetails.getGstPan().trim().toUpperCase();
        if (taxId.matches(AppConstant.PAN_REGEX)) {
            user.setPanCard(taxId);
            user.setGst(null);
        } else {
            user.setGst(taxId);
            user.setPanCard(null);
        }
        user.setJobSiteAddress(checkoutDetails.getJobsiteAddress());
        user.setCity(checkoutDetails.getCity());
        user.setState(checkoutDetails.getState());
        user.setPinCode(checkoutDetails.getPinCode());
    }

    private Cart createEnquiryCart(ProductEnquiry enquiry, Long userId) {
        Cart cart = new Cart();
        cart.setProductId(enquiry.getProductId());
        cart.setUserId(userId);
        cart.setCount(1);
        cart.setLocation(enquiry.getCity());
        cart.setStartDate(null);
        cart.setEndDate(null);
        return cartService.saveCart(cart);
    }

    private Long extractUserId(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated() && authentication.getPrincipal() instanceof User user) {
            return user.getUserId();
        }
        return 0L;
    }

    private CheckoutDetails buildCheckoutDetails(
        ProductEnquiry enquiry,
        Long userId,
        Cart savedCart
    ) {
        CheckoutDetails checkout =
            new CheckoutDetails();
        checkout.setUserId(userId);
        checkout.setCartIds(
            Collections.singletonList(
                savedCart.getCartId()
            )
        );
        checkout.setFirstName(
            enquiry.getFirstName()
        );
        checkout.setEmail(
            enquiry.getEmail()
        );
        checkout.setPhoneNumber(
            enquiry.getPhoneNumber()
        );
        checkout.setCity(
            enquiry.getCity()
        );
        checkout.setDuration(
            enquiry.getRentalPeriod()
        );
        checkout.setCheckoutStatus(
            AppConstant.NEW_ENQUIRY
        );
        return checkout;
    }

    private void sendEnquiryMail(
        CheckoutDetails checkout,
        Product product
    ) {
        Map<String, Object> mailData =
            new HashMap<>();
        mailData.put(
            AppConstant.CHECKOUT,
            checkout
        );
        mailData.put(
            AppConstant.PRODUCT,
            product != null
                ? product
                : AppConstant.DEFAULT_PRODUCT_NAME
        );
        emailService.sendMail(
            emailService.getSalesEmail().trim(),
            AppConstant.NEW_ENQUIRY_SUBJECT +
                checkout.getPhoneNumber(),
            AppConstant.PRODUCT_ENQUIRY_TEMPLATE,
            mailData,
            null
        );
    }
}
