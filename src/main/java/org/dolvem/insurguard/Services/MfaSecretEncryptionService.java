package org.dolvem.insurguard.Services;

public interface MfaSecretEncryptionService {
    String encrypt(String plaintext);
    String decrypt(String encryptedtext);
}
