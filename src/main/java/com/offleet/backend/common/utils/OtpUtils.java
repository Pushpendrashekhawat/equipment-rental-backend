package com.offleet.backend.common.utils;

import java.security.SecureRandom;
import java.time.LocalDateTime;

public final class OtpUtils {

    private static final SecureRandom RANDOM = new SecureRandom();

    private OtpUtils() {}

    /** Generate numeric OTP of given length */
    public static String generateOtp(int length) {
        int min = (int) Math.pow(10, length - 1);
        int max = (int) Math.pow(10, length) - 1;
        return String.valueOf(RANDOM.nextInt(max - min + 1) + min);
    }

    /** OTP expiry time */
    public static LocalDateTime getOtpExpiry(int minutes) {
        return LocalDateTime.now().plusMinutes(minutes);
    }
}

