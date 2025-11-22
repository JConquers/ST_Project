package com.airforce.app.util;

public class ValidationUtils {
    public static void checkNotNull(Object o, String message) {
        if (o == null)
            throw new IllegalArgumentException(message);
    }

    public static void checkPositive(long v, String message) {
        if (v <= 0)
            throw new IllegalArgumentException(message);
    }
}