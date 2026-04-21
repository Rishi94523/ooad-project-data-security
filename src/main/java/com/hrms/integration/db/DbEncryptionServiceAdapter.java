package com.hrms.integration.db;

import com.hrms.security.interfaces.IEncryptionService;

public class DbEncryptionServiceAdapter implements IEncryptionService {
    private final com.hrms.db.repositories.security.IEncryptionService delegate;

    public DbEncryptionServiceAdapter(com.hrms.db.repositories.security.IEncryptionService delegate) {
        this.delegate = delegate;
    }

    @Override
    public String encrypt(String plainText) {
        return delegate.encrypt(plainText);
    }

    @Override
    public String decrypt(String cipherText) {
        return delegate.decrypt(cipherText);
    }

    @Override
    public String mask(String plainText) {
        return delegate.mask(plainText);
    }
}
