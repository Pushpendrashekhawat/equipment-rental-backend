package com.bidforsure.tools.auth.response;

public record GuestResponse(
        String phoneNumber,
        String message,
        String otp
) {
    // 2-arg constructor — used when OTP should NOT be sent in response
    public GuestResponse(String phoneNumber, String message) {
        this(phoneNumber, message, null);  // otp = null, not exposed to client
    }
}
