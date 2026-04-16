package com.hrms.security.model;

public class AccessDecision {
    private final boolean allowed;
    private final String reason;

    public AccessDecision(boolean allowed, String reason) {
        this.allowed = allowed;
        this.reason = reason;
    }

    public boolean isAllowed() {
        return allowed;
    }

    public String getReason() {
        return reason;
    }
}
