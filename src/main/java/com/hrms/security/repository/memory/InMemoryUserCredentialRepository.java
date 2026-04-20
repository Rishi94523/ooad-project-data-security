package com.hrms.security.repository.memory;

import com.hrms.security.model.UserCredential;
import com.hrms.security.repository.IUserCredentialRepository;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class InMemoryUserCredentialRepository implements IUserCredentialRepository {
    private final Map<String, UserCredential> credentialsByUsername = new LinkedHashMap<>();

    public InMemoryUserCredentialRepository(List<UserCredential> credentials) {
        for (UserCredential credential : credentials) {
            credentialsByUsername.put(credential.getUsername(), credential);
        }
    }

    @Override
    public UserCredential findByUsername(String username) {
        return credentialsByUsername.get(username);
    }

    @Override
    public void updateLastLogin(String userId, LocalDateTime timestamp) {
        // In-memory demo repository keeps this as a no-op.
    }
}
