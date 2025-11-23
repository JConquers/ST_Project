package com.airforce.app.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Base {
    private  String code;
    private  int holdingCapacity;
    private  List<String> holdings = new ArrayList<>(); // store Aid strings for simplicity
    private String commanderServiceNumber;

    public Base(String code, int holdingCapacity) {
        this.code = code;
        this.holdingCapacity = holdingCapacity;
    }

    public String getCode() {
        return code;
    }

    public void setHoldings(List<String> holdings){
        this.holdings = holdings;
    }

    public int getHoldingCapacity() {
        return holdingCapacity;
    }

    public List<String> getHoldings() {
        return Collections.unmodifiableList(holdings);
    }

    public boolean canAccept() {
        return holdings.size() < holdingCapacity;
    }

    public void addAircraft(String aid) {
        if (!canAccept())
            throw new IllegalStateException("Base is full");
        holdings.add(aid);
    }

    public void removeAircraft(String aid) {
        holdings.remove(aid);
    }

    public void setCommander(String serviceNumber) {
        this.commanderServiceNumber = serviceNumber;
    }

    public String getCommanderServiceNumber() {
        return commanderServiceNumber;
    }
}