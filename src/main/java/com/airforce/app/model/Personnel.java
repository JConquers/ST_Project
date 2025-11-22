package com.airforce.app.model;

public abstract class Personnel {
    protected final String serviceNumber; // SNxxx
    protected final String name;

    public Personnel(String serviceNumber, String name) {
        this.serviceNumber = serviceNumber;
        this.name = name;
    }

    public String getServiceNumber() {
        return serviceNumber;
    }

    public String getName() {
        return name;
    }
}