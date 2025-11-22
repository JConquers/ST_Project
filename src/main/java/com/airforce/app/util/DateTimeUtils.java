package com.airforce.app.util;

import java.time.Instant;

public class DateTimeUtils {
    public static long hoursBetween(Instant a, Instant b) {
        return java.time.Duration.between(a, b).toHours();
    }
}