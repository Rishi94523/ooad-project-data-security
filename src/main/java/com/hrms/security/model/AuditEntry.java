package com.hrms.security.model;

import java.time.LocalDateTime;

public class AuditEntry {
    private final String userId;
    private final String resource;
    private final String action;
    private final String status;
    private final LocalDateTime timestamp;

    public AuditEntry(String userId, String resource, String action, String status, LocalDateTime timestamp) {
        this.userId = userId;
        this.resource = resource;
        this.action = action;
        this.status = status;
        this.timestamp = timestamp;
    }

    public String getUserId() {
        return userId;
    }

    public String getResource() {
        return resource;
    }

    public String getAction() {
        return action;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}
