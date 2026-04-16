package com.hrms.security.interfaces;

import com.hrms.security.model.AccessDecision;

public interface IAuthorizationService {
    AccessDecision authorize(String userId, String role, String resource, String action);
}
