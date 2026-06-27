package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.supplier.dtos.GstApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
@Slf4j
public class GstVerificationServiceImpl implements GstVerificationService {
    private static final String GST_STATUS_ACTIVE = "Active";
    private static final String GST_SYSTEM_ERROR_KEYWORD = "system error";
    @Value("${gst.api.base-url}")
    private String gstApiBaseUrl;
    @Value("${gst.api.key}")
    private String gstApiKey;
    private final RestTemplate restTemplate;
    @Override
    public GstApiResponse verifyGst(String gstNumber) {
        log.info("Calling GSTINCheck API for: {}", gstNumber);
        try {
            String url = gstApiBaseUrl + "/" + gstApiKey + "/" + gstNumber;
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE);
            HttpEntity<Void> requestEntity = new HttpEntity<>(headers);
            ResponseEntity<GstApiResponse> response = restTemplate.exchange(
                url, HttpMethod.GET, requestEntity, GstApiResponse.class);
            log.info("GST API HTTP status: {} with response body {}", response.getStatusCode(), response.getBody());
            if (response.getStatusCode() != HttpStatus.OK || response.getBody() == null) {
                log.error("GST API error: {}", response.getStatusCode());
                throw new RuntimeException("GST verification failed. Please try again.");
            }
            GstApiResponse gstResponse = response.getBody();
            if (gstResponse.getFlag() == null || !gstResponse.getFlag()) {
                String errorMsg = gstResponse.getMessage();
                if (errorMsg != null && errorMsg.toLowerCase().contains(GST_SYSTEM_ERROR_KEYWORD)) {
                    throw new RuntimeException("GST server is temporarily unavailable. Please try again in a few minutes.");
                }
                log.error("Invalid GST number: {} Error Message: {}", gstNumber, errorMsg);
                throw new RuntimeException("Invalid GST number: " + gstNumber);
            }
            if (gstResponse.getData() == null) {
                throw new RuntimeException("No data returned for GST number: " + gstNumber);
            }
            if (!GST_STATUS_ACTIVE.equalsIgnoreCase(gstResponse.getData().getStatus())) {
                throw new RuntimeException("GST number is not active. Status: " + gstResponse.getData().getStatus());
            }
            log.info("GST verified successfully: {}", gstNumber);
            return gstResponse;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("GST API call failed: {}", e.getMessage(), e);
            throw new RuntimeException("GST verification service unavailable. Please try again later.");
        }
    }
}
