package com.bidforsure.tools.payments;

import com.bidforsure.tools.cartCheckout.models.CheckoutDetails;
import com.bidforsure.tools.cartCheckout.repositories.CheckoutRepository;
import com.bidforsure.tools.constant.AppConstant;
import com.bidforsure.tools.utils.DateTimeUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class RazorpayServiceImpl implements RazorpayService {
    private final CheckoutRepository checkoutRepository;
    private static final Logger log = LoggerFactory.getLogger(RazorpayServiceImpl.class);

    @org.springframework.beans.factory.annotation.Value("${razorpay.callback-url:http://localhost:3000/checkoutPage}")
    private String callbackUrl;

    public RazorpayServiceImpl(CheckoutRepository checkoutRepository) {
        this.checkoutRepository = checkoutRepository;
    }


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
}
