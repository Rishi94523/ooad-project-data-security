package com.hrms.security.interfaces;

public interface IEncryptionService {
    String encrypt(String plainText);

    String decrypt(String cipherText);

    String mask(String plainText);
}
