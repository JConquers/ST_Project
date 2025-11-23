package com.airforce.app.model;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

public abstract class Aircraft {
    protected final String aid; // IAxxx
    protected final String type;
    protected int numberOfEngines;
    protected long flightHours;
    protected long timeToOverhaulHours;
    protected long maxTimeBetweenOverhaulHours;
    protected int numOfOverhaulsDone;
    protected Instant lastOverhaulAt;
    protected boolean underMaintenance;
    protected String baseCode;

    public Aircraft(String aid, String type, int numberOfEngines, long maxTimeBetweenOverhaulHours) {
        this.aid = aid;
        this.type = type;
        this.numberOfEngines = numberOfEngines;
        this.flightHours = 0;
        this.maxTimeBetweenOverhaulHours = maxTimeBetweenOverhaulHours;
        this.timeToOverhaulHours = 24;
        this.numOfOverhaulsDone = 0;
        this.lastOverhaulAt = Instant.now();
        this.underMaintenance = false;
        this.baseCode = null;
    }

    public String getAid() {
        return aid;
    }

    public String getType() {
        return type;
    }

    public long getFlightHours() {
        return flightHours;
    }

    public long getMaxTimeBetweenOverhaul(){
        return this.maxTimeBetweenOverhaulHours;
    }

    public int getNumberOfOverhaulsDone(){
        return this.numOfOverhaulsDone;
    }
    public void setNumberOfOverhaulsDone(int ov){
        this.numOfOverhaulsDone = ov;
    }

    public String getBaseCode() {
        return this.baseCode;
    }

    public void setBaseCode(String s){
        this.baseCode=s;
    }


    public boolean isUnderMaintenance() {
        return underMaintenance;
    }

    public void addFlightHours(long hours) {
        if (hours <= 0)
            throw new IllegalArgumentException("hours must be positive");
        this.flightHours += hours;
    }

    public long hoursSinceLastOverhaul() {
        return Duration.between(lastOverhaulAt, Instant.now()).toHours();
    }

    public boolean needsOverhaul() {
        return (flightHours >= maxTimeBetweenOverhaulHours || hoursSinceLastOverhaul() >= maxTimeBetweenOverhaulHours)
                && !underMaintenance;
    }

    public void performOverhaul() {
        if (underMaintenance)
            return;
        underMaintenance = true;
        this.numOfOverhaulsDone++;
        System.out.println("updated num ofoverhuals: "+ this.numOfOverhaulsDone);
        flightHours = 0;
        lastOverhaulAt = Instant.now();
        underMaintenance = false;
    }

    @Override
    public String toString() {
        return String.format("%s(%s) AID=%s hrs=%d overhauls=%d", this.getClass().getSimpleName(), type, aid,
                flightHours, numOfOverhaulsDone);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Aircraft))
            return false;
        Aircraft a = (Aircraft) o;
        return Objects.equals(aid, a.aid);
    }

    @Override
    public int hashCode() {
        return Objects.hash(aid);
    }
}