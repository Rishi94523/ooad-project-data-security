package com.hrms.security.repository;

import com.hrms.security.model.UserCredential;

import java.time.LocalDateTime;

public interface IUserCredentialRepository {
    UserCredential findByUsername(String username);

    void updateLastLogin(String userId, LocalDateTime timestamp);
}
