package com.hrms.security.service;

import com.hrms.security.interfaces.IAuthenticationService;
import com.hrms.security.model.AuthResult;
import com.hrms.security.model.UserCredential;
import com.hrms.security.model.UserSession;
import com.hrms.security.repository.IUserCredentialRepository;
import com.hrms.security.repository.IUserRoleRepository;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

public class AuthenticationServiceImpl implements IAuthenticationService {
    private final IUserCredentialRepository credentialRepository;
    private final IUserRoleRepository userRoleRepository;

    public AuthenticationServiceImpl(
            IUserCredentialRepository credentialRepository,
            IUserRoleRepository userRoleRepository) {
        this.credentialRepository = credentialRepository;
        this.userRoleRepository = userRoleRepository;
    }

    @Override
    public AuthResult authenticate(String username, String password) {
        UserCredential credential = credentialRepository.findByUsername(username);
        if (credential == null) {
            return new AuthResult(false, null, "Unknown user");
        }
        if (!"ACTIVE".equalsIgnoreCase(credential.getStatus())) {
            return new AuthResult(false, null, "User inactive");
        }
        if (!credential.getPasswordHash().equals(hashPassword(password))) {
            return new AuthResult(false, null, "Invalid credentials");
        }

        String token = UUID.randomUUID().toString();
        credentialRepository.updateLastLogin(credential.getUserId(), LocalDateTime.now());
        return new AuthResult(true, token, "Authenticated");
    }

    @Override
    public UserSession validateToken(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }

        List<String> roles = userRoleRepository.getRolesByUserId("U-1001");
        return new UserSession("U-1001", token, roles, LocalDateTime.now().plusHours(8));
    }

    @Override
    public boolean logout(String token) {
        return token != null && !token.isBlank();
    }

    public static String hashPassword(String password) {
        return Base64.getEncoder().encodeToString(("HRMS::" + password).getBytes(StandardCharsets.UTF_8));
    }
}
