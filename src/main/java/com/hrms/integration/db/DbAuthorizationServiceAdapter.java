package com.hrms.integration.db;

import com.hrms.security.interfaces.IAuthorizationService;
import com.hrms.security.model.AccessDecision;

public class DbAuthorizationServiceAdapter implements IAuthorizationService {
    private final com.hrms.db.repositories.security.IAuthorizationService delegate;

    public DbAuthorizationServiceAdapter(com.hrms.db.repositories.security.IAuthorizationService delegate) {
        this.delegate = delegate;
    }

    @Override
    public AccessDecision authorize(String userId, String role, String resource, String action) {
        com.hrms.db.repositories.security.models.AccessDecision decision =
                delegate.authorize(userId, role, resource, action);
        return new AccessDecision(decision.isAllowed(), decision.getReason());
    }
}
