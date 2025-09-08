package com.bidforsure.tools.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DateTimeUtils {
    public static String dateToken() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd-hh:mm:ss:SSS");
        LocalDateTime now = LocalDateTime.now();
        return dtf.format(now).replaceAll("-","").replaceAll(":","");
    }
}
