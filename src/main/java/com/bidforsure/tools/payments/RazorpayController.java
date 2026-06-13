package com.bidforsure.tools.payments;

import com.bidforsure.tools.cartCheckout.models.CheckoutDetails;
import com.bidforsure.tools.cartCheckout.services.CheckoutService;
import com.bidforsure.tools.lead.enums.PaymentStatus;
import com.bidforsure.tools.lead.repositories.LeadPaymentRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.RequestEntity;
import org.springframework.web.bind.annotation.*;

import static com.bidforsure.tools.lead.constant.LeadConstants.LEAD_PAYMENT_ID;

@RestController
@CrossOrigin
@RequestMapping("/payment")
@AllArgsConstructor
@Slf4j
public class RazorpayController {

    private CheckoutService checkoutService;
    private LeadPaymentRepository leadPaymentRepository;

    @PostMapping
    RequestEntity<?> webhookResponse(@RequestBody String webhookResponse) {
        try {
            log.debug("Razorpay webhook raw payload: {}", webhookResponse);

            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(webhookResponse);

            String orderStatus = rootNode
                    .path("payload")
                    .path("order")
                    .path("entity")
                    .path("status")
                    .asText();
            String orderId = rootNode
                    .path("payload")
                    .path("order")
                    .path("entity")
                    .path("receipt")
                    .asText();

            log.info("Payment webhook received: order={}, status={}", orderId, orderStatus);
            if (orderId.startsWith(LEAD_PAYMENT_ID)) {
                leadPaymentRepository.findById(Long.parseLong(orderId.replace(LEAD_PAYMENT_ID, ""))).ifPresent(leadPayment -> {
                    leadPayment.setPaymentStatus("paid".equalsIgnoreCase(orderStatus) ? PaymentStatus.PAID : PaymentStatus.FAILED);
                    leadPaymentRepository.save(leadPayment);
                });
                log.info("Payment for lead payment= {} marked as PAID", orderId.replace(LEAD_PAYMENT_ID, ""));
            } else {

                CheckoutDetails existing = this.checkoutService.getById(Long.parseLong(orderId.replace("OrderId", "")));
                if (existing != null) {
                    existing.setCheckoutStatus("PAID");
                    existing.setBankReferenceStaus("PAID");
                    existing.setBankReferenceMessage("Paid Successfully");
                    this.checkoutService.saveCheckout(existing);
                    log.info("Payment confirmed: order={} marked as PAID", orderId);
                }
            }

        } catch (JsonProcessingException e) {
            log.error("Failed to process payment webhook", e);
            throw new RuntimeException(e);
        }

        return null;
    }

    @PostMapping("/")
    RequestEntity<?> response(@RequestBody RazorPayResponse response) {
        log.debug("Razorpay callback response: {}", response);
        return null;
    }
}
