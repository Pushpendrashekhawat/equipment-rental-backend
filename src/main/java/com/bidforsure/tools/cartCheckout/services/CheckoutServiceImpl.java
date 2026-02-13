package com.bidforsure.tools.cartCheckout.services;

import com.bidforsure.tools.cartCheckout.models.CheckoutDetails;
import com.bidforsure.tools.cartCheckout.repositories.CheckoutRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
@Slf4j
public class CheckoutServiceImpl implements CheckoutService{

    private final CheckoutRepository checkoutRepository;

    @Override
    public CheckoutDetails saveCheckout(CheckoutDetails details) {
        return  checkoutRepository.save(details);
    }

    @Override
    public void updateCheckout(CheckoutDetails details) {
        log.info("Updating checkout with ID: {}", details.getCheckoutId());
        if (!checkoutRepository.existsById(details.getCheckoutId())) {
            throw new RuntimeException("Checkout not found with ID: " + details.getCheckoutId());
        }
        checkoutRepository.save(details);  // save acts as update if ID is present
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
        Pageable pageable = PageRequest.of(start,size);
        return checkoutRepository.findAll(pageable);
    }

    @Override
    public CheckoutDetails getById(long checkoutId) {
        log.info("Fetching checkout by ID: {}", checkoutId);
        Optional<CheckoutDetails> optional = checkoutRepository.findById(checkoutId);
        return optional.orElseThrow(() -> new RuntimeException("Checkout not found with ID: " + checkoutId));
    }
}
