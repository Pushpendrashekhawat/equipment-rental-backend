package com.bidforsure.tools.payments;

import com.bidforsure.tools.cartCheckout.models.CheckoutDetails;
import com.bidforsure.tools.cartCheckout.services.CheckoutService;
import com.bidforsure.tools.utils.DateTimeUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@AllArgsConstructor
public class RazorpayServiceImpl implements RazorpayService {
    private CheckoutService checkoutService;
    private static final Logger log = LoggerFactory.getLogger(RazorpayServiceImpl.class);



    @Override
    public String createLink(CheckoutDetails savedCheckoutDetails, double amount) {
        String url = RazorpayConfig.url;
        log.debug("Processing wallet deposit - Pay Amount {}", amount);


        int payableAmount = (int) (amount);
        String orderId = "OrderId" + savedCheckoutDetails.getCheckoutId();
        String orderDetails = "book the order for " + savedCheckoutDetails.getJobsiteAddress();
        String customerName = savedCheckoutDetails.getFirstName();
        String contactNumber = "+91"+savedCheckoutDetails.getPhoneNumber();
        String email = savedCheckoutDetails.getEmail();
        String productName = "";
        String webHookUrl = "http://localhost:8080/checkoutPage";
        String payload = "{\n" +
                "  \"amount\": "+payableAmount+",\n" +
                "  \"currency\": \"INR\",\n" +
                "  \"accept_partial\": false,\n" +
                "  \"first_min_partial_amount\": "+payableAmount+",\n" +
                "  \"expire_by\": "+DateTimeUtils.linkExpireTime()+",\n" +
                "  \"reference_id\": \""+orderId+"\",\n" +
                "  \"description\": \""+orderDetails+"\",\n" +
                "  \"customer\": {\n" +
                "    \"name\": \""+customerName+"\",\n" +
                "    \"contact\": \""+contactNumber+"\",\n" +
                "    \"email\": \""+email+"\"\n" +
                "  },\n" +
                "  \"notify\": {\n" +
                "    \"sms\": true,\n" +
                "    \"email\": true\n" +
                "  },\n" +
                "  \"reminder_enable\": true,\n" +
                "  \"notes\": {\n" +
                "    \"policy_name\": \""+productName+"\"\n" +
                "  },\n" +
                "  \"callback_url\": \""+webHookUrl+"\",\n" +
                "  \"callback_method\": \"get\"\n" +
                "}";
            log.info("Payload {}", payload);
        try {
            // Headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", RazorpayConfig.authKey());

            HttpEntity<String> entity = new HttpEntity<>(payload, headers);

            // RestTemplate
            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
            log.info("response {}",response);
            log.info("responseBody {}",response.getBody());
            System.out.println("Response Code: " + response.getStatusCode());
            System.out.println("Response Body: " + response.getBody());

            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(response.getBody());

            savedCheckoutDetails.setCheckoutStatus("PENDING");
            savedCheckoutDetails.setOrderId(orderId);
            savedCheckoutDetails.setBankPaymentLink(rootNode.get("short_url").asText());
            savedCheckoutDetails.setBankReferenceId(rootNode.get("id").asText());
            savedCheckoutDetails.setBankReferenceStaus("PENDING");
            savedCheckoutDetails.setBankReferenceMessage("PAYMENT Link Generate");
            savedCheckoutDetails.setTotalAmountPay(0);
            this.checkoutService.saveCheckout(savedCheckoutDetails);
            // Extract short_url
            return rootNode.get("short_url").asText();
        } catch (JsonProcessingException e) {
            log.error("error {}",e.toString());
            return "error";
        }
    }
}
