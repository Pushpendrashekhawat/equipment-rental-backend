package com.bidforsure.tools.cartCheckout.services;

import com.bidforsure.tools.cartCheckout.dto.AddCartItemRequest;
import com.bidforsure.tools.cartCheckout.dto.UpdateCartItemRequest;
import com.bidforsure.tools.cartCheckout.models.Cart;
import com.bidforsure.tools.cartCheckout.models.CartItems;
import com.bidforsure.tools.cartCheckout.repositories.CartRepo;
import com.bidforsure.tools.lead.enums.TenureUnit;
import com.bidforsure.tools.products.models.Product;
import com.bidforsure.tools.products.models.ProductPrice;
import com.bidforsure.tools.products.repositories.ProductPriceRepo;
import com.bidforsure.tools.products.repositories.ProductRepo;
import com.bidforsure.tools.users.models.User;
import com.bidforsure.tools.utils.DateTimeUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class CartServiceImpl implements CartService {

    private static final BigDecimal GST_RATE = new BigDecimal("0.18");

    private final CartRepo cartRepo;
    private final ProductRepo productRepo;
    private final ProductPriceRepo productPriceRepo;

    @Override
    @Transactional
    public Cart addToCart(AddCartItemRequest request, String guestCartId) {
        User user = getAuthenticatedUserOrNull();
        Product product = productRepo.findById(request.getProductId()).orElseThrow(() -> new RuntimeException("Product not found"));
        Cart cart = getOrCreateCart(user, guestCartId);
        CartItems cartItem = new CartItems();
        cartItem.setProduct(product);
        cartItem.setStartDate(DateTimeUtils.parseDate(request.getStartDate(), DateTimeUtils.DATE_FORMAT_3));
        cartItem.setEndDate(DateTimeUtils.parseDate(request.getEndDate(), DateTimeUtils.DATE_FORMAT_3));
        cartItem.setTenureValue(request.getTenureValue());
        cartItem.setTenureUnit(request.getTenureUnit());
        cartItem.setLocation(request.getLocation().trim());
        cartItem.setQuantity(request.getQuantity() != null ? request.getQuantity() : 1);
        BigDecimal totalRate = calculateTotalRate(product, request);
        cartItem.setTotalRate(totalRate);
        cart.addCartItem(cartItem);
        recalculateCartTotals(cart);
        Cart savedCart = cartRepo.save(cart);
        log.info("Product {} added to cart {} for {}", product.getId(), savedCart.getCartId(), getCartOwnerLog(user, guestCartId));
        return savedCart;
    }

    @Override
    @Transactional
    public Cart updateCartItem(Long cartItemId, UpdateCartItemRequest request, String guestCartId) {
        User user = getAuthenticatedUserOrNull();
        Cart cart = getCart(user, guestCartId);
        CartItems cartItem = findCartItem(cart, cartItemId);
        cartItem.setStartDate(DateTimeUtils.parseDate(request.getStartDate(), DateTimeUtils.DATE_FORMAT_3));
        cartItem.setEndDate(DateTimeUtils.parseDate(request.getEndDate(), DateTimeUtils.DATE_FORMAT_3));
        cartItem.setTenureValue(request.getTenureValue());
        cartItem.setTenureUnit(request.getTenureUnit());
        cartItem.setLocation(request.getLocation().trim());
        cartItem.setQuantity(request.getQuantity() != null ? request.getQuantity() : 1);
        AddCartItemRequest rateRequest = new AddCartItemRequest();
        rateRequest.setProductId(cartItem.getProduct().getId());
        rateRequest.setStartDate(request.getStartDate());
        rateRequest.setEndDate(request.getEndDate());
        rateRequest.setTenureValue(request.getTenureValue());
        rateRequest.setTenureUnit(request.getTenureUnit());
        rateRequest.setLocation(request.getLocation());
        rateRequest.setQuantity(request.getQuantity() != null ? request.getQuantity() : 1);
        BigDecimal totalRate = calculateTotalRate(cartItem.getProduct(), rateRequest);
        cartItem.setTotalRate(totalRate);
        recalculateCartTotals(cart);
        Cart savedCart = cartRepo.save(cart);
        log.info("Cart item {} updated in cart {} for {}", cartItemId, cart.getCartId(), getCartOwnerLog(user, guestCartId));
        return savedCart;
    }

    @Override
    @Transactional
    public void removeCartItem(Long cartItemId, String guestCartId) {
        User user = getAuthenticatedUserOrNull();
        Cart cart = getCart(user, guestCartId);
        CartItems cartItem = findCartItem(cart, cartItemId);
        cart.removeCartItem(cartItem);
        recalculateCartTotals(cart);
        cartRepo.save(cart);

        log.info("Cart item {} removed from cart {} for {}", cartItemId, cart.getCartId(), getCartOwnerLog(user, guestCartId));
    }

    @Override
    @Transactional
    public Cart getCurrentUserCart(String guestCartId) {
        User user = getAuthenticatedUserOrNull();
        return getOrCreateCart(user, guestCartId);
    }

    @Override
    @Transactional
    public void clearCart(String guestCartId) {
        User user = getAuthenticatedUserOrNull();
        Cart cart = getCart(user, guestCartId);
        cart.getCartItems().clear();
        recalculateCartTotals(cart);
        cartRepo.save(cart);
        log.info("Cart {} cleared for {}", cart.getCartId(), getCartOwnerLog(user, guestCartId));
    }

    @Transactional
    @Override
    public void clearCart(Cart cart) {
        cart.getCartItems().clear();
        recalculateCartTotals(cart);
        cartRepo.save(cart);
    }

    /**
     * Returns the authenticated user.
     * <p>
     * Returns null when the request is anonymous.
     */
    private User getAuthenticatedUserOrNull() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication instanceof AnonymousAuthenticationToken) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof User user) {
            return user;
        }
        return null;
    }

    /**
     * Returns the existing cart or creates a new cart.
     * <p>
     * Behaviour:
     * <p>
     * 1. Anonymous user:
     * - Find cart using guestCartId.
     * - Create guest cart when it does not exist.
     * <p>
     * 2. Authenticated user without guestCartId:
     * - Find user's cart.
     * - Create user's cart when it does not exist.
     * <p>
     * 3. Authenticated user with guestCartId:
     * - Find the user's cart.
     * - Find the guest cart.
     * - Merge guest cart items into user's cart.
     * - Delete the guest cart.
     */
    private Cart getOrCreateCart(User user, String guestCartId) {
        if (user != null) {
            if (guestCartId != null && !guestCartId.isBlank()) {
                return getOrMergeUserCart(user, guestCartId);
            }
            return cartRepo.findByUserUserId(user.getUserId()).orElseGet(() -> createUserCart(user));
        }
        if (guestCartId == null || guestCartId.isBlank()) {
            guestCartId = UUID.randomUUID().toString();
        }
        String finalGuestCartId = guestCartId;
        return cartRepo.findByGuestCartId(guestCartId).orElseGet(() -> createGuestCart(finalGuestCartId));
    }

    /**
     * Returns the user's cart and merges the guest cart into it
     * when a guest cart exists.
     */
    private Cart getOrMergeUserCart(User user, String guestCartId) {

        Cart userCart = cartRepo.findByUserUserId(user.getUserId()).orElseGet(() -> createUserCart(user));
        Cart guestCart = cartRepo.findByGuestCartId(guestCartId).orElse(null);
        if (guestCart == null) {
            return userCart;
        }
        mergeCartItems(userCart, guestCart);
        recalculateCartTotals(userCart);
        Cart savedUserCart = cartRepo.save(userCart);
        cartRepo.delete(guestCart);
        log.info("Guest cart {} merged into user cart {} for user {}", guestCartId, savedUserCart.getCartId(), user.getUserId());
        return savedUserCart;
    }

    /**
     * Moves all items from the guest cart to the user's cart.
     * <p>
     * Existing guest cart items are preserved as separate cart items.
     * This is intentional because the same product can have different
     * rental dates, tenure, location or pricing.
     */
    private void mergeCartItems(Cart userCart, Cart guestCart) {
        for (CartItems guestItem : guestCart.getCartItems()) {
            userCart.addCartItem(guestItem);
        }
        guestCart.getCartItems().clear();
    }

    private Cart createUserCart(User user) {
        Cart cart = createEmptyCart();
        cart.setUser(user);
        return cartRepo.save(cart);
    }

    private Cart createGuestCart(String guestCartId) {
        Cart cart = createEmptyCart();
        cart.setGuestCartId(guestCartId);
        return cartRepo.save(cart);
    }

    private Cart createEmptyCart() {
        Cart cart = new Cart();
        cart.setEstimatedRentalCharges(BigDecimal.ZERO);
        cart.setGstAmount(BigDecimal.ZERO);
        cart.setSubtotal(BigDecimal.ZERO);
        cart.setTotal(BigDecimal.ZERO);
        return cart;
    }

    /**
     * Gets the cart belonging to the current user or guest session.
     */
    private Cart getCart(User user, String guestCartId) {
        if (user != null) {
            return cartRepo.findByUserUserId(user.getUserId()).orElseThrow(() -> new RuntimeException("Cart not found"));
        }
        validateGuestCartId(guestCartId);
        return cartRepo.findByGuestCartId(guestCartId).orElseThrow(() -> new RuntimeException("Cart not found"));
    }

    /**
     * Finds a cart item only inside the already-authorized cart.
     * <p>
     * This prevents a user from modifying another user's cart item
     * merely by knowing its cartItemId.
     */
    private CartItems findCartItem(Cart cart, Long cartItemId) {

        return cart.getCartItems().stream().filter(item -> item.getCartItemId().equals(cartItemId)).findFirst().orElseThrow(() -> new RuntimeException("Cart item not found"));
    }

    private void validateDates(LocalDateTime startDate, LocalDateTime endDate) {

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }
    }

    private void validateTenure(Integer tenureValue, TenureUnit tenureUnit) {
        if (tenureValue == null || tenureValue < 1) {
            throw new IllegalArgumentException("Tenure value must be greater than 0");
        }
        if (tenureUnit == null) {
            throw new IllegalArgumentException("Tenure unit is required");
        }
    }

    private void validateGuestCartId(String guestCartId) {
        if (guestCartId == null || guestCartId.isBlank()) {
            throw new IllegalArgumentException("Guest cart ID is required");
        }
    }

    /**
     * Recalculates cart-level amounts from cart items.
     * <p>
     * estimatedRentalCharges = sum of item totalRate
     * gstAmount              = estimatedRentalCharges * 18%
     * subtotal               = estimatedRentalCharges + GST
     * total                  = subtotal
     */
    private void recalculateCartTotals(Cart cart) {
        BigDecimal estimatedRentalCharges = cart.getCartItems().stream().map(CartItems::getTotalRate).filter(rate -> rate != null).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
        BigDecimal gstAmount = estimatedRentalCharges.multiply(GST_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal subtotal = estimatedRentalCharges.add(gstAmount).setScale(2, RoundingMode.HALF_UP);
        cart.setEstimatedRentalCharges(estimatedRentalCharges);
        cart.setGstAmount(gstAmount);
        cart.setSubtotal(subtotal);
        cart.setTotal(subtotal);
    }

    private BigDecimal calculateTotalRate(Product product, AddCartItemRequest request) {
        ProductPrice productPrice = productPriceRepo.findFirstByProductIdAndIsDeletedFalse(product.getId()).orElseThrow(() -> new RuntimeException("Product price not available"));
        if (request.getStartDate() != null && !request.getStartDate().isBlank() && request.getEndDate() != null && !request.getEndDate().isBlank()) {
            LocalDateTime startDate = DateTimeUtils.parseDate(request.getStartDate(), DateTimeUtils.DATE_FORMAT_3);
            LocalDateTime endDate = DateTimeUtils.parseDate(request.getEndDate(), DateTimeUtils.DATE_FORMAT_3);
            if (startDate == null || endDate == null) {
                throw new IllegalArgumentException("Invalid rental start or end date");
            }
            return calculatePriceByDateRange(productPrice, startDate, endDate).multiply(request.getQuantity() != null ? BigDecimal.valueOf(request.getQuantity()) : BigDecimal.ONE).setScale(2, RoundingMode.HALF_UP);
        }
        if (request.getTenureValue() != null && request.getTenureUnit() != null) {
            return calculatePriceByTenure(productPrice, request.getTenureValue(), request.getTenureUnit()).multiply(request.getQuantity() != null ? BigDecimal.valueOf(request.getQuantity()) : BigDecimal.ONE).setScale(2, RoundingMode.HALF_UP);
        }
        throw new IllegalArgumentException("Rental dates or tenure is required");
    }

    private BigDecimal calculatePriceByDateRange(ProductPrice productPrice, LocalDateTime startDate, LocalDateTime endDate) {
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }
        long days = ChronoUnit.DAYS.between(startDate.toLocalDate(), endDate.toLocalDate());
        if (days <= 0) {
            throw new IllegalArgumentException("Rental period must be at least one day");
        }
        long months = ChronoUnit.MONTHS.between(startDate.toLocalDate(), endDate.toLocalDate());
        if (months > 0 && startDate.toLocalDate().plusMonths(months).equals(endDate.toLocalDate())) {
            return BigDecimal.valueOf(productPrice.getAmountMonthly()).multiply(BigDecimal.valueOf(months)).setScale(2, RoundingMode.HALF_UP);
        }
        if (days % 7 == 0) {
            long weeks = days / 7;
            return BigDecimal.valueOf(productPrice.getAmountWeekly()).multiply(BigDecimal.valueOf(weeks)).setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.valueOf(productPrice.getAmountDaily()).multiply(BigDecimal.valueOf(days)).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculatePriceByTenure(ProductPrice productPrice, Integer tenureValue, TenureUnit tenureUnit) {
        if (tenureValue < 1) {
            throw new IllegalArgumentException("Tenure value must be greater than 0");
        }
        BigDecimal rate = switch (tenureUnit) {
            case DAYS -> BigDecimal.valueOf(productPrice.getAmountDaily());
            case MONTHS -> BigDecimal.valueOf(productPrice.getAmountMonthly());
            case YEARS -> BigDecimal.valueOf(productPrice.getAmountMonthly()).multiply(BigDecimal.valueOf(12));
            default -> throw new IllegalArgumentException("Unsupported tenure unit: " + tenureUnit);
        };
        return rate.multiply(BigDecimal.valueOf(tenureValue)).setScale(2, RoundingMode.HALF_UP);
    }


    private String getCartOwnerLog(User user, String guestCartId) {
        if (user != null) {
            return "user " + user.getUserId();
        }
        return "guest " + guestCartId;
    }
}
