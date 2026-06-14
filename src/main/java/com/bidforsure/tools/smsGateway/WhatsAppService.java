package com.bidforsure.tools.smsGateway;

import com.bidforsure.tools.whatsapp.WhatsAppOtpRequest;
import com.bidforsure.tools.whatsapp.WhatsAppProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class WhatsAppService {
    private static final Logger log = LoggerFactory.getLogger(WhatsAppService.class);
    private final WhatsAppProperties props;
    private final WebClient webClient;
    public WhatsAppService(WhatsAppProperties props, WebClient whatsAppWebClient) {
        this.props = props;
        this.webClient = whatsAppWebClient;
    }
    /**
     * Sends OTP via WhatsApp template message.
     *
     * @Async  — fire-and-forget: login/resend-otp endpoints respond instantly,
     *           Meta API call happens in a background thread.
     *
     * @Retryable — if Meta API fails transiently, retries up to 3 times:
     *              attempt 1 → wait 1s → attempt 2 → wait 2s → attempt 3 → give up.
     */
    @Async
    @Retryable(
        retryFor = { ResponseStatusException.class },
        maxAttempts = 3,
        backoff = @Backoff(delay = 1000, multiplier = 2)
    )
    public void sendOtp(String mobile, String otp) {
        String normalizedMobile = normalizeMobile(mobile);
        WhatsAppOtpRequest requestBody = new WhatsAppOtpRequest(
            normalizedMobile,
            props.getOtpTemplateName(),
            props.getOtpTemplateLanguage(),
            otp
        );
        try {
            String response = webClient.post()
                .uri("/" + props.getPhoneNumberId() + "/messages")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();
            log.info("WhatsApp OTP sent successfully to {}. Meta response: {}",
                normalizedMobile, response);
        } catch (WebClientResponseException e) {
            log.error("WhatsApp API error for {} — HTTP {}: {}",
                normalizedMobile, e.getStatusCode(), e.getResponseBodyAsString());
            // Thrown so @Retryable can catch and retry
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                "Failed to send WhatsApp OTP. Retrying...");
        } catch (Exception e) {
            log.error("Unexpected error sending WhatsApp OTP to {}: {}",
                normalizedMobile, e.getMessage());
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                "OTP delivery failed.");
        }
    }
    /**
     * Meta API requires number without '+' prefix.
     * E.g. +919876543210 → 919876543210
     */
    private String normalizeMobile(String mobile) {
        if (mobile == null || mobile.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Mobile number is required");
        }
        // Strip + if present → +918385859992 becomes 918385859992
        if (mobile.startsWith("+")) {
            return mobile.substring(1);
        }
        // 10 digit Indian number → add 91 prefix → 8385859992 becomes 918385859992
        if (mobile.length() == 10) {
            return "91" + mobile;
        }
        // Already has country code → return as is → 918385859992
        return mobile;
    }
}
