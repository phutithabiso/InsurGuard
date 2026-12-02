package org.dolvem.insurguard.Services.Implentations;

import org.dolvem.insurguard.Services.implementation.MfaSecretEncryptionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;


public class MfaSecretEncryptionServiceImplTest {
    private MfaSecretEncryptionServiceImpl encryptionService;

    @BeforeEach
    void setUp() {
        // Test-only AES-256 key. Never use this key in production.
        String testKey = Base64.getEncoder()
                .encodeToString(new byte[32]);

        encryptionService =
                new MfaSecretEncryptionServiceImpl(testKey);
    }

    @Test
    void shouldEncryptAndDecryptSuccessfully() {

        String originalSecret = "MY_TEST_MFA_SECRET";

        String encryptedSecret = encryptionService.encrypt(originalSecret);

        assertNotNull(encryptedSecret);
        assertNotEquals(originalSecret, encryptedSecret);

        byte[] decodedBytes = Base64.getDecoder().decode(encryptedSecret);

        System.out.println("Base64 string length: " + encryptedSecret.length());
        System.out.println("Decoded payload length: " + decodedBytes.length);

        assertTrue(decodedBytes.length >= 28,
                "Encrypted payload must contain at least 12 nonce bytes and 16 tag bytes");

        String decryptedSecret = encryptionService.decrypt(encryptedSecret);

        assertEquals(originalSecret, decryptedSecret);
    }

    @Test
    void shouldGenerateDifferentCiphertextForSameSecret() {
        String secret = "JBSWY3DPEHPK3PXP";

        String firstEncryption =
                encryptionService.encrypt(secret);

        String secondEncryption =
                encryptionService.encrypt(secret);

        assertNotEquals(firstEncryption, secondEncryption);
    }

    @Test
    void shouldRejectNullPlaintext() {
        assertThrows(
                IllegalArgumentException.class,
                () -> encryptionService.encrypt(null)
        );
    }

    @Test
    void shouldRejectBlankPlaintext() {
        assertThrows(
                IllegalArgumentException.class,
                () -> encryptionService.encrypt(" ")
        );
    }

    @Test
    void shouldRejectNullEncryptedText() {
        assertThrows(
                IllegalArgumentException.class,
                () -> encryptionService.decrypt(null)
        );
    }

    @Test
    void shouldRejectInvalidBase64Ciphertext() {
        assertThrows(
                IllegalStateException.class,
                () -> encryptionService.decrypt("not-valid-base64!")
        );
    }

    @Test
    void shouldRejectTamperedCiphertext() {
        String encrypted =
                encryptionService.encrypt("JBSWY3DPEHPK3PXP");

        byte[] encryptedBytes =
                Base64.getDecoder().decode(encrypted);

        // Change one byte in the authentication tag.
        encryptedBytes[encryptedBytes.length - 1] ^= 1;

        String tamperedCiphertext =
                Base64.getEncoder().encodeToString(encryptedBytes);

        assertThrows(
                IllegalStateException.class,
                () -> encryptionService.decrypt(tamperedCiphertext)
        );
    }

    @Test
    void shouldRejectInvalidKeyLength() {
        String invalidKey = Base64.getEncoder()
                .encodeToString(new byte[16]);

        assertThrows(
                IllegalArgumentException.class,
                () -> new MfaSecretEncryptionServiceImpl(invalidKey)
        );
    }
}

