package org.dolvem.insurguard.Services.implementation;

import org.dolvem.insurguard.Services.IdentityEncryptionService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;

@Service
public class IdentityEncryptionServiceImpl implements IdentityEncryptionService {
    private static String ALGORITHM = "AES/GCM/NoPadding";
    private static final int NONCE_LENGTH = 12;
    private static final int TAG_LENGTH = 128;
    private static final int KEY_LENGTH = 32;

    private final SecretKeySpec secretKey;
    private final SecureRandom secureRandom = new SecureRandom();

    public IdentityEncryptionServiceImpl(
            @Value("${INSURGUARD_IDENTITY_ENCRYPTION_KEY}")
            String encodedKey, SecretKeySpec secretKey) {
        byte[] key = Base64.getDecoder().decode(encodedKey);

        if (key.length != KEY_LENGTH) {
            throw new IllegalArgumentException("Identity encryption key must contain exactly 32 bytes");
        }
        this.secretKey = new SecretKeySpec(key, "AES");
    }
    @Override
    public String encrypt(String identityNumber) {

        if (identityNumber == null || identityNumber.isBlank()) {
            throw new IllegalArgumentException(
                    "Identity number cannot be empty"
            );
        }

        try {
            byte[] nonce = new byte[NONCE_LENGTH];
            secureRandom.nextBytes(nonce);

            Cipher cipher = Cipher.getInstance(ALGORITHM);

            cipher.init(
                    Cipher.ENCRYPT_MODE,
                    secretKey,
                    new GCMParameterSpec(TAG_LENGTH, nonce)
            );

            byte[] encrypted = cipher.doFinal(
                    identityNumber.trim().getBytes(StandardCharsets.UTF_8)
            );

            ByteBuffer buffer = ByteBuffer.allocate(
                    nonce.length + encrypted.length
            );

            buffer.put(nonce);
            buffer.put(encrypted);

            return Base64.getEncoder().encodeToString(buffer.array());

        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException(
                    "Could not encrypt identity number",
                    exception
            );
        }
    }

    @Override
    public String decrypt(String encryptedIdentityNumber) {

        if (encryptedIdentityNumber == null
                || encryptedIdentityNumber.isBlank()) {
            throw new IllegalArgumentException("Encrypted identity number cannot be empty");
        }

        try {
            byte[] decoded = Base64.getDecoder().decode(
                    encryptedIdentityNumber
            );

            if (decoded.length <= NONCE_LENGTH + 16) {
                throw new IllegalArgumentException("Invalid encrypted identity data");
            }

            ByteBuffer buffer = ByteBuffer.wrap(decoded);

            byte[] nonce = new byte[NONCE_LENGTH];
            buffer.get(nonce);

            byte[] encrypted = new byte[buffer.remaining()];
            buffer.get(encrypted);

            Cipher cipher = Cipher.getInstance(ALGORITHM);

            cipher.init(
                    Cipher.DECRYPT_MODE,
                    secretKey,
                    new GCMParameterSpec(TAG_LENGTH, nonce)
            );

            byte[] decrypted = cipher.doFinal(encrypted);

            return new String(decrypted, StandardCharsets.UTF_8);

        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Could not decrypt identity number", exception);
        }
    }
}