package com.airforce.app.model;

public class FlyingRecord {
    private final String aviatorSn;
    private final String aid;
    private final long hours;

    public FlyingRecord(String aviatorSn, String aid, long hours) {
        this.aviatorSn = aviatorSn;
        this.aid = aid;
        this.hours = hours;
    }

    public String getAviatorSn() {
        return aviatorSn;
    }

    public String getAid() {
        return aid;
    }

    public long getHours() {
        return hours;
    }
}