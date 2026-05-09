package com.bidforsure.tools.cartCheckout.services;

import com.bidforsure.tools.cartCheckout.models.Cart;
import com.bidforsure.tools.cartCheckout.models.CheckoutDetails;
import com.bidforsure.tools.cartCheckout.models.OrdersRequestModel;
import com.bidforsure.tools.cartCheckout.repositories.CheckoutRepository;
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
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.Principal;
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
    private UserRepo userRepo;

    private static final String PAN_REGEX = "^[A-Z]{5}[0-9]{4}[A-Z]$";
    private static final String GST_REGEX = "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$";

    @Transactional
    @Override
    public CheckoutDetails saveCheckout(CheckoutDetails checkoutDetails) {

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
        double amount = saved.isPartial() ? saved.getPartialAmount() : saved.getSubTotal();
//        Razorpay
        String paymentLink = razorpayService.createLink(saved, amount);
        saved.setBankPaymentLink(paymentLink);
        saved.setTotalAmountPay(amount);
//        Mail data
        Map<String, Object> mailData = new HashMap<>();
        mailData.put("checkout", saved);
        mailData.put("productNames", productNames);
//        Email service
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
    public CheckoutDetails saveEnquiry(Principal principal, ProductEnquiry enquiry) {

        CheckoutDetails checkoutDetails = new CheckoutDetails();

        if (principal != null) {
            // 2. id user login
            userRepo.getUserByPhoneNumber(principal.getName())
                .ifPresent(user -> checkoutDetails.setUserId(user.getUserId()));
        } else {
            // 3. 0 is use for guest user
            checkoutDetails.setUserId(0);
        }
        if (enquiry.getFirstName() == null || enquiry.getFirstName().isBlank())
            throw new IllegalArgumentException("First name is required.");
        if (enquiry.getPhoneNumber() == null || enquiry.getPhoneNumber().isBlank())
            throw new IllegalArgumentException("Phone number cannot be empty");

        // Map enquiry data to checkout details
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

    @Override
    public Page<OrdersRequestModel> getOrdersDetailsByUserId(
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

            OrdersRequestModel response =
                new OrdersRequestModel();

            // MAIN DETAILS
            response.setOrderId(checkout.getOrderId());

            response.setDuration(checkout.getDuration());

            response.setLocation(
                checkout.getCity() + ", " + checkout.getState()
            );

            response.setStatus(
                checkout.getCheckoutStatus()
            );

            response.setAmount(
                checkout.getTotalAmountPay()
            );

            response.setDuration(
                checkout.getDuration()
            );

            // PRODUCT DETAILS
            List<OrdersRequestModel.ProductDetails> productDetailsList = new ArrayList<>();
            if (checkout.getCartIds() != null && !checkout.getCartIds().isEmpty()) {
                List<Cart> carts = cartService.getByIds(checkout.getCartIds());
                for (Cart cart : carts) {
                    Product product = productRepo.findById(cart.getProductId()).orElse(null);
                    if (product != null) {
                        OrdersRequestModel.ProductDetails productDetails = new OrdersRequestModel.ProductDetails();
                        productDetails.setProductId(product.getId());

//                        // Get product image (first available image)
//                        if (product.getImages() != null && !product.getImages().isEmpty()) {
//                            String imageName = product.getImages().get(0).getImageName();
//                            productDetails.setProductName(imageName);
//                        }

                        productDetailsList.add(productDetails);
                    }
                }
            }
            response.setProductDetails(productDetailsList);


            // BUYER DETAILS
            OrdersRequestModel.BuyerDetails buyerDetails =
                new OrdersRequestModel.BuyerDetails();

            buyerDetails.setFirstName(
                checkout.getFirstName()
            );

            buyerDetails.setLastName(
                checkout.getLastName()
            );

            buyerDetails.setPhoneNumber(
                checkout.getPhoneNumber()
            );

            buyerDetails.setGstNumber(
                checkout.getGstPan()
            );

            buyerDetails.setJobsiteAddress(
                checkout.getJobsiteAddress()
            );

            buyerDetails.setPinCode(
                checkout.getPinCode()
            );

            buyerDetails.setCity(
                checkout.getCity()
            );

            buyerDetails.setState(
                checkout.getState()
            );

            buyerDetails.setEmail(
                checkout.getEmail()
            );

            response.setBuyerDetails(
                buyerDetails
            );


            // PAYMENT DETAILS
            OrdersRequestModel.PaymentDetails paymentDetails =
                new OrdersRequestModel.PaymentDetails();

            paymentDetails.setRentalCharges(
                checkout.getRentalCharge()
            );

            paymentDetails.setGst(
                checkout.getTotalGST()
            );

            paymentDetails.setTotal(
                checkout.getTotalAmountPay()
            );

            response.setPaymentDetails(
                paymentDetails
            );


            // IMAGE DETAILS
            OrdersRequestModel.Images images =
                new OrdersRequestModel.Images();

            // Set icon number from the first product image
//            String iconNumber = null;
//            if (checkout.getCartIds() != null && !checkout.getCartIds().isEmpty()) {
//                List<Cart> carts = cartService.getByIds(checkout.getCartIds());
//                if (!carts.isEmpty()) {
//                    Product firstProduct = productRepo.findById(carts.get(0).getProductId()).orElse(null);
//                    if (firstProduct != null && firstProduct.getImages() != null && !firstProduct.getImages().isEmpty()) {
//                        String imageName = firstProduct.getImages().get(0).getImageName();
//                        // Extract only the numeric part from image name (remove path and extension)
//                        if (imageName != null) {
//                            // Remove file extension and path, keep only numbers
//                            String fileName = imageName.replaceAll(".*/", "").replaceAll("\\.[^.]*$", "");
//                            iconNumber = fileName.replaceAll("[^0-9]", "");
//                        }
//                    }
//                }
//            }
//            images.setIcon(iconNumber);

            response.setImages(images);

            return response;
        });
    }
}
