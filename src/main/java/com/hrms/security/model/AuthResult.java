package com.hrms.security.model;

public class AuthResult {
    private final boolean authenticated;
    private final String token;
    private final String message;

    public AuthResult(boolean authenticated, String token, String message) {
        this.authenticated = authenticated;
        this.token = token;
        this.message = message;
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

    public String getToken() {
        return token;
    }

    public String getMessage() {
        return message;
    }
}
