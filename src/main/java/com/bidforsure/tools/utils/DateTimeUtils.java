package com.bidforsure.tools.utils;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public class DateTimeUtils {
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
}
