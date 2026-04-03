package com.offleet.backend.common.smsGateway;


import kong.unirest.HttpResponse;
import kong.unirest.Unirest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class MsgService {

    private static final String MSG91_URL = "https://control.msg91.com/api/v5/flow";

    @Value("${msg91.auth-key}")
    private String authKey;

    /**
     * Send OTP via MSG91
     */
    public HttpResponse<String> sendOtp(
            String phoneNumber,
            String otp,
            String templateId
    ) {

        String requestBody = """
                {
                  "template_id": "%s",
                  "short_url": "0",
                  "recipients": [
                    {
                      "mobiles": "91%s",
                      "VAR1": "%s"
                    }
                  ]
                }
                """.formatted(templateId, phoneNumber, otp);

        return Unirest.post(MSG91_URL)
                .header("accept", "application/json")
                .header("authkey", authKey)
                .header("content-type", "application/json")
                .body(requestBody)
                .asString();
    }
}