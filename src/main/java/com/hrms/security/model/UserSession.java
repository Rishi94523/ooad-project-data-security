package com.hrms.security.model;

import java.time.LocalDateTime;
import java.util.List;

public class UserSession {
    private final String userId;
    private final String token;
    private final List<String> roles;
    private final LocalDateTime expiresAt;

    public UserSession(String userId, String token, List<String> roles, LocalDateTime expiresAt) {
        this.userId = userId;
        this.token = token;
        this.roles = roles;
        this.expiresAt = expiresAt;
    }

    public String getUserId() {
        return userId;
    }

    public String getToken() {
        return token;
    }

    public List<String> getRoles() {
        return roles;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }
}
