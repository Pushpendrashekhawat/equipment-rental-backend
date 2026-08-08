package com.bidforsure.tools.supplier.services;

import com.bidforsure.tools.supplier.dtos.GstApiResponse;
import com.bidforsure.tools.supplier.dtos.GstinVerifyRequest;
import com.bidforsure.tools.supplier.dtos.GstinVerifyResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClientException;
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
    @Value("${cashfree.gstin.url}")
    private String gstinUrl;
    @Value("${cashfree.client-id}")
    private String clientId;
    @Value("${cashfree.client-secret}")
    private String clientSecret;
    private final ObjectMapper objectMapper;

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

    @Override
    public GstinVerifyResponse verifyGstV1(String gstNumber) {

        log.info("Calling Cashfree GSTIN Check API for: {}", gstNumber);
        GstinVerifyRequest request = new GstinVerifyRequest();
        request.setGstin(gstNumber);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-client-id", clientId);
        headers.set("x-client-secret", clientSecret);
        HttpEntity<GstinVerifyRequest> entity = new HttpEntity<>(request, headers);
        try {

            ResponseEntity<GstinVerifyResponse> response = restTemplate.exchange(gstinUrl, HttpMethod.POST, entity, GstinVerifyResponse.class);
            if (response.getStatusCode() == HttpStatus.OK) {
                log.info("Cashfree GSTIN API call successful for: {}", gstNumber);
            } else {
                log.error("Cashfree GSTIN API call failed for: {}. Status: {}, Response: {}", gstNumber, response.getStatusCode(), response.getBody());
                throw new RuntimeException("GSTIN verification failed with status: " + response.getStatusCode());
            }
            GstinVerifyResponse responseBody = response.getBody();
            log.info("Cashfree GSTIN API response: {}", responseBody);
            if (responseBody == null) {
                log.error("Cashfree GSTIN API returned empty response for: {}", gstNumber);
                throw new RuntimeException("Empty response from GSTIN verification API");
            }
            if (Boolean.TRUE.equals(responseBody.getValid())) {
                log.info("GSTIN is valid: {}", gstNumber);
            } else {
                log.error("GSTIN is invalid in verification. GSTIN: {}, Message: {}", gstNumber, responseBody.getMessage());
                throw new RuntimeException("Invalid GSTIN: " + gstNumber);
            }
            return responseBody;
        } catch (HttpClientErrorException | HttpServerErrorException ex) {
            log.error("Cashfree GSTIN verification failed. Status: {}, Response: {}", ex.getStatusCode(), ex.getResponseBodyAsString(), ex);
            throw new RuntimeException("GSTIN verification failed: " + ex.getResponseBodyAsString(), ex);
        } catch (RestClientException ex) {
            log.error("Error while calling Cashfree GSTIN verification API for: {}", gstNumber, ex);
            throw new RuntimeException("Unable to call GSTIN verification API", ex);
        }
    }
}
