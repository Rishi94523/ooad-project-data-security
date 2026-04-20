package com.hrms.security.service;

import com.hrms.security.interfaces.IAuthorizationService;
import com.hrms.security.model.AccessDecision;
import com.hrms.security.repository.IPermissionRepository;

import java.util.List;

public class AuthorizationServiceImpl implements IAuthorizationService {
    private final IPermissionRepository permissionRepository;

    public AuthorizationServiceImpl(IPermissionRepository permissionRepository) {
        this.permissionRepository = permissionRepository;
    }

    @Override
    public AccessDecision authorize(String userId, String role, String resource, String action) {
        List<String> permissions = permissionRepository.getPermissionsByRole(role);
        String permissionKey = resource + ":" + action;
        if (permissions.contains(permissionKey)) {
            return new AccessDecision(true, "Access granted for " + userId);
        }
        return new AccessDecision(false, "Missing permission " + permissionKey);
    }
}
