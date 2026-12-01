package org.dolvem.insurguard.Services.implementation;

public interface MfaSecretEncryptionService {
    String encrypt(String plaintext);
    String decrypt(String encryptedtext);
}
