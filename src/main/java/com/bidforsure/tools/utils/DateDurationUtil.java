package com.bidforsure.tools.utils;

import com.bidforsure.tools.constant.AppConstant;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class DateDurationUtil {

    private DateDurationUtil() {
    }

    private static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern(AppConstant.DATE_FORMAT);

    private static final DateTimeFormatter[] DATE_FORMATTERS = {DateTimeFormatter.ofPattern(AppConstant.DATE_FORMAT), DateTimeFormatter.ofPattern(AppConstant.DATE_FORMAT_2), DateTimeFormatter.ofPattern(AppConstant.DATE_FORMAT), DateTimeFormatter.ofPattern(AppConstant.DATE_FORMAT_2)};

    public static String formatDate(LocalDateTime dateTime) {

        if (dateTime == null) {
            return "";
        }

        return dateTime.format(DISPLAY_FORMAT);
    }

    public static LocalDate parseDate(String date) {
        if (date == null || date.isBlank()) {
            return null;
        }
        for (DateTimeFormatter formatter : DATE_FORMATTERS) {
            try {
                return LocalDate.parse(date, formatter);
            } catch (Exception ignored) {
            }
        }
        try {
            return OffsetDateTime.parse(date).toLocalDate();
        } catch (Exception ignored) {
        }
        return null;
    }

    public static String calculateDuration(String startDate, String endDate, String fallback) {
        LocalDate start = parseDate(startDate);
        LocalDate end = parseDate(endDate);
        if (start == null || end == null) {
            return fallback;
        }
        long totalDays = ChronoUnit.DAYS.between(start, end);
        if (totalDays <= 0) {
            return fallback;
        }
        if (totalDays < 30) {
            return totalDays + AppConstant.DAYS;
        }
        long months = totalDays / 30;
        long remainingDays = totalDays % 30;
        StringBuilder duration = new StringBuilder();
        duration.append(months).append(AppConstant.MONTH);
        if (months > 1) {
            duration.append("s");
        }
        if (remainingDays > 0) {
            duration.append(" ").append(remainingDays).append(AppConstant.DAYS);
        }
        return duration.toString();
    }
}
