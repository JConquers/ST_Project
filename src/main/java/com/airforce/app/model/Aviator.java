package com.airforce.app.model;

import java.util.HashMap;
import java.util.Map;

public class Aviator extends Personnel {
    private Map<String, Long> hoursByAircraft = new HashMap<>();

    public Aviator(String serviceNumber, String name) {
        super(serviceNumber, name);
    }

    public void logFlight(String aid, long hours) {
        if (hours <= 0)
            throw new IllegalArgumentException("hours must be positive");
        hoursByAircraft.put(aid, hoursByAircraft.getOrDefault(aid, 0L) + hours);
    }

    public long getTotalHours() {
        return hoursByAircraft.values().stream().mapToLong(Long::longValue).sum();
    }

    public long getHoursOnAircraft(String aid) {
        return hoursByAircraft.getOrDefault(aid, 0L);
    }
}