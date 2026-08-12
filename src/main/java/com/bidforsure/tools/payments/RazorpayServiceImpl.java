package com.bidforsure.tools.payments;

import com.bidforsure.tools.cartCheckout.models.CheckoutDetails;
import com.bidforsure.tools.cartCheckout.repositories.CheckoutRepository;
import com.bidforsure.tools.constant.AppConstant;
import com.bidforsure.tools.lead.enums.PaymentType;
import com.bidforsure.tools.lead.models.Lead;
import com.bidforsure.tools.lead.models.LeadPayment;
import com.bidforsure.tools.lead.repositories.LeadPaymentRepository;
import com.bidforsure.tools.utils.DateTimeUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

import static com.bidforsure.tools.lead.constant.LeadConstants.LEAD_PAYMENT_ID;

@Service
public class RazorpayServiceImpl implements RazorpayService {
    private final CheckoutRepository checkoutRepository;
    private final RestTemplate restTemplate;
    private final LeadPaymentRepository leadPaymentRepository;
    private final ObjectMapper objectMapper;
    private static final Logger log = LoggerFactory.getLogger(RazorpayServiceImpl.class);

    public RazorpayServiceImpl(CheckoutRepository checkoutRepository, RestTemplate restTemplate, LeadPaymentRepository leadPaymentRepository, ObjectMapper objectMapper) {
        this.checkoutRepository = checkoutRepository;
        this.restTemplate = restTemplate;
        this.leadPaymentRepository = leadPaymentRepository;
        this.objectMapper = objectMapper;
    }

    @org.springframework.beans.factory.annotation.Value("${razorpay.callback-url:http://localhost:3000/checkoutPage}")
    private String callbackUrl;

    @Override
    public String createLink(CheckoutDetails savedCheckoutDetails, double amount) {
        String url = RazorpayConfig.url;

//        here multiply is 100 because Razorpay accept amount in paise not in rupees
        int payableAmount = (int) (amount * 100);
        String orderId = "OrderId" + savedCheckoutDetails.getCheckoutId();
        String orderDetails = "book the order for " + savedCheckoutDetails.getJobsiteAddress();
        String customerName = savedCheckoutDetails.getFirstName();
        String contactNumber = AppConstant.IN_CODE + savedCheckoutDetails.getPhoneNumber();
        String email = savedCheckoutDetails.getEmail();
        String productName = "";
        String payload = "{\n" + "  \"amount\": " + payableAmount + ",\n" + "  \"currency\": \"INR\",\n" + "  \"accept_partial\": false,\n" + "  \"first_min_partial_amount\": " + payableAmount + ",\n" + "  \"expire_by\": " + DateTimeUtils.linkExpireTime() + ",\n" + "  \"reference_id\": \"" + orderId + "\",\n" + "  \"description\": \"" + orderDetails + "\",\n" + "  \"customer\": {\n" + "    \"name\": \"" + customerName + "\",\n" + "    \"contact\": \"" + contactNumber + "\",\n" + "    \"email\": \"" + email + "\"\n" + "  },\n" + "  \"notify\": {\n" + "    \"sms\": true,\n" + "    \"email\": true\n" + "  },\n" + "  \"reminder_enable\": true,\n" + "  \"notes\": {\n" + "    \"policy_name\": \"" + productName + "\"\n" + "  },\n" + "  \"callback_url\": \"" + callbackUrl + "\",\n" + "  \"callback_method\": \"get\"\n" + "}";
        log.info("Creating payment link for order={}, amount=INR {}", orderId, amount);
        log.debug("Razorpay payload: {}", payload);
        try {
            // Headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", RazorpayConfig.authKey());

            HttpEntity<String> entity = new HttpEntity<>(payload, headers);

            // RestTemplate
            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(response.getBody());

            savedCheckoutDetails.setCheckoutStatus("PENDING");
            savedCheckoutDetails.setOrderId(orderId);
            savedCheckoutDetails.setBankPaymentLink(rootNode.get("short_url").asText());
            savedCheckoutDetails.setBankReferenceId(rootNode.get("id").asText());
            savedCheckoutDetails.setBankReferenceStaus("PENDING");
            savedCheckoutDetails.setBankReferenceMessage("PAYMENT Link Generate");
            savedCheckoutDetails.setTotalAmountPay(0);
            checkoutRepository.save(savedCheckoutDetails);
            String shortUrl = rootNode.get("short_url").asText();
            log.info("Payment link created successfully for order={}, razorpayRef={}, link={}", orderId, rootNode.get("id").asText(), shortUrl);
            return shortUrl;
        } catch (Exception e) {
            log.error("Payment link creation failed for order={}, error={}", orderId, e.getMessage(), e);
            return "error";
        }
    }

    @Transactional
    @Override
    public String createPaymentLink(Lead lead, LeadPayment leadPayment) {

        int payableAmount = (int) (leadPayment.getAmount() * 100);
        Map<String, Object> payload = buildPayload(lead, payableAmount, leadPayment);
        try {
            log.info("Creating payment link for leadNumber = {}, amount = {}", lead.getLeadNumber(), payableAmount);
            JsonNode response = createRazorpayPaymentLink(payload);
            updateLeadPaymentDetails(leadPayment, response, payableAmount);
            return response.get("short_url").asText();
        } catch (Exception ex) {
            log.error("Failed to create payment link for lead={}", lead.getLeadNumber(), ex);
            throw new RuntimeException("Unable to create payment link");
        }
    }

    private LeadPayment updateLeadPaymentDetails(LeadPayment payment, JsonNode response, int payableAmount) {
        payment.setBankPaymentLink(response.get("short_url").asText());
        payment.setTransactionId(response.get("id").asText());
        payment.setPaymentGatewayReferenceId(response.get("id").asText());
        return leadPaymentRepository.save(payment);
    }

    private Map<String, Object> buildPayload(Lead lead, int payableAmount, LeadPayment leadPayment) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("amount", payableAmount);
        payload.put("currency", "INR");
        payload.put("accept_partial", false);
        payload.put("first_min_partial_amount", payableAmount);
        payload.put("expire_by", Instant.now().plus(30, ChronoUnit.MINUTES).getEpochSecond());
        payload.put("reference_id", LEAD_PAYMENT_ID + leadPayment.getPaymentId());
        payload.put("description", "Booking amount for lead " + lead.getLeadNumber());
        Map<String, Object> customer = new HashMap<>();
        customer.put("name", lead.getUser().getFullName());
        customer.put("contact", AppConstant.IN_CODE + lead.getUser().getPhoneNumber());
        customer.put("email", lead.getUser().getEmail());
        payload.put("customer", customer);
        Map<String, Object> notify = new HashMap<>();
        notify.put("sms", true);
        notify.put("email", true);
        payload.put("notify", notify);
        payload.put("reminder_enable", true);
        Map<String, Object> notes = new HashMap<>();
        notes.put("leadNumber", lead.getLeadNumber());
        payload.put("notes", notes);
        payload.put("callback_url", callbackUrl);
        payload.put("callback_method", "get");
        return payload;
    }

    private JsonNode createRazorpayPaymentLink(Map<String, Object> payload) throws JsonProcessingException {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(HttpHeaders.AUTHORIZATION, RazorpayConfig.authKey());
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);
        log.info("Razorpay payload: {}", payload);
        ResponseEntity<String> response = restTemplate.exchange(RazorpayConfig.url, HttpMethod.POST, entity, String.class);
        log.info("Razorpay response: {}", response.getBody());
        return objectMapper.readTree(response.getBody());
    }
}
