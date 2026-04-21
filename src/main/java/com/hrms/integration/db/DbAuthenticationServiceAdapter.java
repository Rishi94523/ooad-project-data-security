package com.hrms.integration.db;

import com.hrms.security.interfaces.IAuthenticationService;
import com.hrms.security.model.AuthResult;
import com.hrms.security.model.UserSession;

import java.time.LocalDateTime;
import java.util.List;

public class DbAuthenticationServiceAdapter implements IAuthenticationService {
    private final com.hrms.db.repositories.security.IAuthenticationService delegate;

    public DbAuthenticationServiceAdapter(com.hrms.db.repositories.security.IAuthenticationService delegate) {
        this.delegate = delegate;
    }

    @Override
    public AuthResult authenticate(String username, String password) {
        com.hrms.db.repositories.security.models.AuthResult result = delegate.authenticate(username, password);
        return new AuthResult(result.isSuccess(), result.getToken(), result.getMessage());
    }

    @Override
    public UserSession validateToken(String token) {
        com.hrms.db.repositories.security.models.UserSession session = delegate.validateToken(token);
        if (session == null) {
            return null;
        }
        LocalDateTime expiresAt = session.getLoginTimestamp() == null
                ? LocalDateTime.now().plusHours(8)
                : session.getLoginTimestamp().plusHours(8);
        return new UserSession(session.getUserId(), session.getToken(), List.of(), expiresAt);
    }

    @Override
    public boolean logout(String token) {
        return delegate.logout(token);
    }
}
