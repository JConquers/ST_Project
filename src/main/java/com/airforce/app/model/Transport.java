package com.airforce.app.model;

public class Transport extends Aircraft {
    private int payloadCapacityKg;

    public Transport(String aid, int numberOfEngines, long maxTimeBetweenOverhaulHours, int payloadCapacityKg) {
        super(aid, "Transport", numberOfEngines, maxTimeBetweenOverhaulHours);
        this.payloadCapacityKg = payloadCapacityKg;
    }

    public int getPayloadCapacityKg() {
        return payloadCapacityKg;
    }
}