package org.dolvem.insurguard.Services.implementation;

import org.dolvem.insurguard.Services.MfaSecretEncryptionService;
import org.springframework.beans.factory.annotation.Value;


import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;

public class MfaSecretEncryptionServiceImpl implements MfaSecretEncryptionService {
    private static final String ALGORITHM = "AES/GCM/NoPadding";

    private static final int NONCE_LENGTH = 12;
    private static final int TAG_LENGTH = 128;
    private static final int KEY_LENGTH = 32;

    private final SecretKeySpec secretKey;
    private final SecureRandom secureRandom;

    public MfaSecretEncryptionServiceImpl(
            @Value("${app.security.mfa.encryption-key}") String base64Key) {
        byte[] keyBytes;
        try {
            keyBytes = Base64.getDecoder().decode(base64Key);
        }catch(IllegalArgumentException e) {
            throw new IllegalArgumentException(e.getMessage());
        }
        if (keyBytes.length != KEY_LENGTH) {
            throw new IllegalArgumentException("MFA encryption key length is invalid");
        }
        this.secretKey = new SecretKeySpec(keyBytes,"AES");
        this.secureRandom = new SecureRandom();
    }

    @Override
    public String encrypt(String plaintext) {

        if(plaintext == null || plaintext.isBlank()) {
            throw new IllegalArgumentException("Secret text cannot be empty");

        }
        try {
            byte[] nonce = new byte[NONCE_LENGTH];
            secureRandom.nextBytes(nonce);
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            GCMParameterSpec parameterSpec = new GCMParameterSpec(TAG_LENGTH, nonce);

            cipher.init(
                    Cipher.ENCRYPT_MODE,
                    secretKey,
                    parameterSpec
            );
            byte[] encryptedBytes = cipher.doFinal(
                    plaintext.getBytes(StandardCharsets.UTF_8)
            );
            ByteBuffer buffer = ByteBuffer.allocate(
                    nonce.length + encryptedBytes.length);
            buffer.put(nonce);
            buffer.put(encryptedBytes);

            return Base64.getEncoder().encodeToString(buffer.array());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Unable to encrypt text using MFA encryption", e);
        }

    }

    @Override
    public String decrypt(String encryptedtext) {
        if(encryptedtext == null || encryptedtext.isBlank()) {
            throw new IllegalArgumentException("Secret text cannot be empty");
        }
        try{
            byte[] encryptedBytes = Base64.getDecoder().decode(encryptedtext);
            if(encryptedBytes.length != NONCE_LENGTH) {
                throw new IllegalArgumentException("MFA encryption key length is invalid");

            }
            ByteBuffer buffer = ByteBuffer.wrap(encryptedBytes);
            byte[] nonce = new byte[NONCE_LENGTH];
            buffer.get(nonce);
            byte[] cipherText = new byte[buffer.remaining()];
            buffer.get(cipherText);
            Cipher cipher = Cipher.getInstance(ALGORITHM);

            GCMParameterSpec parameterSpec = new GCMParameterSpec(TAG_LENGTH, nonce);

            cipher.init(
                    Cipher.DECRYPT_MODE,
                    secretKey,
                    parameterSpec
            );
            byte[] decrytedBytes = cipher.doFinal(cipherText);
  return  new  String(decrytedBytes, StandardCharsets.UTF_8);

        }catch(GeneralSecurityException e) {
            throw new IllegalStateException("Unable to decrypt text using MFA encryption", e);

        }
    }
}
