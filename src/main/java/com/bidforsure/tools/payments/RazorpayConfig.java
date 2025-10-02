package com.bidforsure.tools.payments;

import java.util.Base64;

public class RazorpayConfig {

//    static String id="rzp_test_RAqNTP1VLTcncN";
//    static String key="pgkeQZ3WofjZAA93IqNbqZq5";

    // production
    static String id="rzp_live_RN0DxCXt5Iu3RA";
    static String key="2srCBH4dTVuojD0KBtnTTOjO";


    // mayank
//    static String id="rzp_test_RENEmx6sojC4tz";
//    static String key="7Hu13enMA7D328aaZa1ckq3A";


    // Urls
    static String url = "https://api.razorpay.com/v1/payment_links";


    static String authKey() {
        String credentials = id + ":" + key;
        return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes());
    }

}
