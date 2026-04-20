package com.hrms.security.service;

import com.hrms.security.interfaces.IEncryptionService;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class EncryptionServiceImpl implements IEncryptionService {
    @Override
    public String encrypt(String plainText) {
        if (plainText == null) {
            return null;
        }
        return "enc:" + Base64.getEncoder().encodeToString(plainText.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public String decrypt(String cipherText) {
        if (cipherText == null || !cipherText.startsWith("enc:")) {
            return cipherText;
        }
        String encodedValue = cipherText.substring(4);
        return new String(Base64.getDecoder().decode(encodedValue), StandardCharsets.UTF_8);
    }

    @Override
    public String mask(String plainText) {
        if (plainText == null || plainText.isBlank()) {
            return plainText;
        }
        if (plainText.length() <= 4) {
            return "****";
        }
        return plainText.substring(0, 2) + "****" + plainText.substring(plainText.length() - 2);
    }
}
