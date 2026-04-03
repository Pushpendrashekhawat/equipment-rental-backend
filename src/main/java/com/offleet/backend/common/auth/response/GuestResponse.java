package com.offleet.backend.common.auth.response;

public record GuestResponse(
        String phoneNumber,
        String message,
        String otp
) {}
