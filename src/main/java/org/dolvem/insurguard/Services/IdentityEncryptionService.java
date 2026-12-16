package org.dolvem.insurguard.Services;

public interface IdentityEncryptionService {

    String encrypt(String identityNumber);

    String decrypt(String encryptedIdentityNumber);
}
