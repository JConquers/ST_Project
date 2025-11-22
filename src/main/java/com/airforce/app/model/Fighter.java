package com.airforce.app.model;

public class Fighter extends Aircraft {
    private boolean hasAfterburner;

    public Fighter(String aid, int numberOfEngines, long maxTimeBetweenOverhaulHours, boolean hasAfterburner) {
        super(aid, "Fighter", numberOfEngines, maxTimeBetweenOverhaulHours);
        this.hasAfterburner = hasAfterburner;
    }

    public boolean hasAfterburner() {
        return hasAfterburner;
    }
}