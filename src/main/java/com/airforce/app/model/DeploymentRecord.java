package com.airforce.app.model;

import java.time.Instant;

public class DeploymentRecord {
    private final String aid;
    private final String baseCode;
    private final Instant deployedAt;

    public DeploymentRecord(String aid, String baseCode) {
        this.aid = aid;
        this.baseCode = baseCode;
        this.deployedAt = Instant.now();
    }

    public String getAid() {
        return aid;
    }

    public String getBaseCode() {
        return baseCode;
    }

    public Instant getDeployedAt() {
        return deployedAt;
    }
}