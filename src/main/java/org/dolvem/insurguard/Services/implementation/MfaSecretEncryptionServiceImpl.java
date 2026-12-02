
package org.dolvem.insurguard.Services.implementation;

import org.dolvem.insurguard.Services.MfaSecretEncryptionService;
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
public class MfaSecretEncryptionServiceImpl implements MfaSecretEncryptionService {

    private static final String ALGORITHM = "AES/GCM/NoPadding";

    private static final int NONCE_LENGTH = 12;
    private static final int TAG_LENGTH_BITS = 128;
    private static final int TAG_LENGTH_BYTES = TAG_LENGTH_BITS / 8;
    private static final int KEY_LENGTH = 32;

    private final SecretKeySpec secretKey;
    private final SecureRandom secureRandom;

    public MfaSecretEncryptionServiceImpl(
            @Value("${app.security.mfa.encryption-key}") String base64Key) {

        byte[] keyBytes;

        try {
            keyBytes = Base64.getDecoder().decode(base64Key);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "MFA encryption key must be valid Base64", e
            );
        }

        if (keyBytes.length != KEY_LENGTH) {
            throw new IllegalArgumentException(
                    "MFA encryption key must decode to exactly 32 bytes"
            );
        }

        this.secretKey = new SecretKeySpec(keyBytes, "AES");
        this.secureRandom = new SecureRandom();
    }

    @Override
    public String encrypt(String plaintext) {

        if (plaintext == null || plaintext.isBlank()) {
            throw new IllegalArgumentException(
                    "Secret text cannot be empty"
            );
        }

        try {
            // Generate a unique 12-byte nonce.
            byte[] nonce = new byte[NONCE_LENGTH];
            secureRandom.nextBytes(nonce);

            Cipher cipher = Cipher.getInstance(ALGORITHM);

            // GCMParameterSpec expects the tag length in BITS.
            GCMParameterSpec parameterSpec =
                    new GCMParameterSpec(TAG_LENGTH_BITS, nonce);

            cipher.init(
                    Cipher.ENCRYPT_MODE,
                    secretKey,
                    parameterSpec
            );

            byte[] encryptedBytes = cipher.doFinal(
                    plaintext.getBytes(StandardCharsets.UTF_8)
            );

            // Store nonce followed by ciphertext and authentication tag.
            ByteBuffer buffer = ByteBuffer.allocate(
                    nonce.length + encryptedBytes.length
            );

            buffer.put(nonce);
            buffer.put(encryptedBytes);

            return Base64.getEncoder().encodeToString(buffer.array());

        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(
                    "Unable to encrypt text using MFA encryption", e
            );
        }
    }

    @Override
    public String decrypt(String encryptedText) {

        if (encryptedText == null || encryptedText.isBlank()) {
            throw new IllegalArgumentException(
                    "Secret text cannot be empty"
            );
        }

        final byte[] encryptedBytes;

        try {
            encryptedBytes = Base64.getDecoder().decode(encryptedText);

        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(
                    "Invalid Base64 encrypted MFA secret", e
            );
        }

        // Ensure the nonce and authentication tag are present.
        if (encryptedBytes.length < NONCE_LENGTH + TAG_LENGTH_BYTES) {
            throw new IllegalStateException(
                    "Invalid encrypted MFA secret: insufficient data"
            );
        }

        try {
            ByteBuffer buffer = ByteBuffer.wrap(encryptedBytes);

            // Extract the nonce.
            byte[] nonce = new byte[NONCE_LENGTH];
            buffer.get(nonce);

            // Extract ciphertext and authentication tag.
            byte[] cipherText = new byte[buffer.remaining()];
            buffer.get(cipherText);

            Cipher cipher = Cipher.getInstance(ALGORITHM);

            // GCMParameterSpec expects the tag length in BITS.
            GCMParameterSpec parameterSpec =
                    new GCMParameterSpec(TAG_LENGTH_BITS, nonce);

            cipher.init(
                    Cipher.DECRYPT_MODE,
                    secretKey,
                    parameterSpec
            );

            byte[] decryptedBytes = cipher.doFinal(cipherText);

            return new String(
                    decryptedBytes,
                    StandardCharsets.UTF_8
            );

        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(
                    "Unable to decrypt MFA secret: authentication failed", e
            );
        }
    }
}
