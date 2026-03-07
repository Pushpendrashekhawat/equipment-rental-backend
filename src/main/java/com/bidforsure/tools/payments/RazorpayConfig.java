package com.bidforsure.tools.payments;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Base64;

@Component
public class RazorpayConfig {

    static String id;
    static String key;
    static String url;

    @Value("${razorpay.key-id}")
    public void setId(String id) {
        RazorpayConfig.id = id;
    }

    @Value("${razorpay.key-secret}")
    public void setKey(String key) {
        RazorpayConfig.key = key;
    }

    @Value("${razorpay.api-url:https://api.razorpay.com/v1/payment_links}")
    public void setUrl(String url) {
        RazorpayConfig.url = url;
    }

    static String authKey() {
        String credentials = id + ":" + key;
        return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes());
    }
}
