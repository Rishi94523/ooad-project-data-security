package com.hrms.security.model;

public class UserCredential {
    private final String userId;
    private final String username;
    private final String passwordHash;
    private final String status;

    public UserCredential(String userId, String username, String passwordHash, String status) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.status = status;
    }

    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getStatus() {
        return status;
    }
}
