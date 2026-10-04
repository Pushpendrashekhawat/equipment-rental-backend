package com.bidforsure.tools.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class DateTimeUtils {
    private static final Logger LOG = LoggerFactory.getLogger(DateTimeUtils.class);
    public static String DATE_FORMAT_1 = "dd MMM yyyy";
    public static String DATE_FORMAT_2 = "yyyy-MM-dd";
    public static String DATE_FORMAT_3 = "yyyy-MM-dd HH:mm:ss";
    public static String dateToken() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd-hh:mm:ss:SSS");
        LocalDateTime now = LocalDateTime.now();
        return dtf.format(now).replaceAll("-","").replaceAll(":","");
    }

    public static String linkExpireTime(){
        // Asia/Kolkata zone
        ZoneId zoneId = ZoneId.of("Asia/Kolkata");

        // Current IST time + 30 minutes
        LocalDateTime expiryTime = LocalDateTime.now(zoneId).plusMinutes(30);

        // Convert to epoch seconds in UTC
        long expireBy = expiryTime.toEpochSecond(ZoneOffset.UTC);
        return expireBy+"";
    }

    public static String formatDate(LocalDate date, String format) {
        if (date == null) {
            return null;
        }
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
            return date.format(formatter);
        } catch (IllegalArgumentException e) {
            LOG.error("Invalid date format pattern: {} {} ", format, e);
            return null;
        }
    }

    public static String formatDate(LocalDateTime date, String format) {
        if (date == null) {
            return null;
        }
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
            return date.format(formatter);
        } catch (IllegalArgumentException e) {
            LOG.error("Invalid date time format pattern: {} {} ", format, e);
            return null;
        }
    }

    public static LocalDateTime parseDate(String date, String format) {
        if (date == null || date.isBlank()) {
            return null;
        }
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
            return LocalDateTime.parse(date, formatter);
        } catch (DateTimeParseException | IllegalArgumentException e) {
            LOG.error("Invalid date/time value or format: date={}, format={}", date, format, e);
            return null;
        }
    }
}
