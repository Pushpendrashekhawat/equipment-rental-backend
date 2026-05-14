package com.bidforsure.tools.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class DateDurationUtil {

    private DateDurationUtil() {
    }

    private static final DateTimeFormatter DISPLAY_FORMAT =
        DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private static final DateTimeFormatter[] DATE_FORMATTERS = {
        DateTimeFormatter.ofPattern("dd-MM-yyyy"),
        DateTimeFormatter.ofPattern("yyyy-MM-dd"),
        DateTimeFormatter.ofPattern("dd/MM/yyyy"),
        DateTimeFormatter.ofPattern("yyyy/MM/dd")
    };

    public static String formatDate(
        LocalDateTime dateTime
    ) {

        if (dateTime == null) {
            return "";
        }

        return dateTime.format(DISPLAY_FORMAT);
    }

    public static LocalDate parseDate(
        String date
    ) {

        if (date == null || date.isBlank()) {
            return null;
        }

        // NORMAL DATE FORMATS
        for (DateTimeFormatter formatter
            : DATE_FORMATTERS) {

            try {

                return LocalDate.parse(
                    date,
                    formatter
                );

            } catch (Exception ignored) {
            }
        }

        // ISO FORMAT
        try {

            return OffsetDateTime
                .parse(date)
                .toLocalDate();

        } catch (Exception ignored) {
        }

        return null;
    }

    public static String calculateDuration(
        String startDate,
        String endDate,
        String fallback
    ) {

        LocalDate start = parseDate(startDate);

        LocalDate end = parseDate(endDate);

        if (start == null || end == null) {
            return fallback;
        }

        long totalDays =
            ChronoUnit.DAYS.between(start, end);

        if (totalDays <= 0) {
            return fallback;
        }

        // LESS THAN 30 DAYS
        if (totalDays < 30) {

            return totalDays + " days";
        }

        long months = totalDays / 30;

        long remainingDays = totalDays % 30;

        StringBuilder duration =
            new StringBuilder();

        duration.append(months)
            .append(" month");

        if (months > 1) {
            duration.append("s");
        }

        if (remainingDays > 0) {

            duration.append(" ")
                .append(remainingDays)
                .append(" days");
        }

        return duration.toString();
    }
}
