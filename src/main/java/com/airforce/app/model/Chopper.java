package com.airforce.app.model;

public class Chopper extends Aircraft {
    private boolean hasRotorEscapeSystem;

    public Chopper(String aid, int numberOfEngines, long maxTimeBetweenOverhaulHours, boolean hasRotorEscapeSystem) {
        super(aid, "Chopper", numberOfEngines, maxTimeBetweenOverhaulHours);
        this.hasRotorEscapeSystem = hasRotorEscapeSystem;
    }

    public boolean hasRotorEscapeSystem() {
        return hasRotorEscapeSystem;
    }
}