package com.airforce.app.model;

public class Reconnaissance extends Aircraft {
    private boolean hasStealth;

    public Reconnaissance(String aid, int numberOfEngines, long maxTimeBetweenOverhaulHours, boolean hasStealth) {
        super(aid, "Reconnaissance", numberOfEngines, maxTimeBetweenOverhaulHours);
        this.hasStealth = hasStealth;
    }

    public boolean hasStealth() {
        return hasStealth;
    }
}