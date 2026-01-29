package com.bidforsure.tools.auth.response;

public record GuestResponse(
        String phoneNumber,
        String otp,
        String message
) {}
