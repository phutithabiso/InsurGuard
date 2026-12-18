package org.dolvem.insurguard.Services.Implentations;

import org.dolvem.insurguard.Services.implementation.IdentityEncryptionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class IdentityEncryptionServiceImplTest {

    private IdentityEncryptionServiceImpl encryptionService;

    @BeforeEach
    void setUp() {
        // Test-only AES-256 key. Never use this in production.
        String testKey = Base64.getEncoder()
                .encodeToString(new byte[32]);

        encryptionService = new IdentityEncryptionServiceImpl(testKey);
    }

    @Test
    void shouldEncryptAndDecryptSuccessfully() {
        String original = "0000000000000";

        String encrypted = encryptionService.encrypt(original);

        assertNotNull(encrypted);
        assertNotEquals(original, encrypted);
        assertEquals(original, encryptionService.decrypt(encrypted));
    }

    @Test
    void shouldGenerateDifferentCiphertextForSameIdentity() {
        String identity = "0000000000000";

        String first = encryptionService.encrypt(identity);
        String second = encryptionService.encrypt(identity);

        assertNotEquals(first, second);
    }

    @Test
    void shouldRejectNullIdentityNumber() {
        assertThrows(
                IllegalArgumentException.class,
                () -> encryptionService.encrypt(null)
        );
    }

    @Test
    void shouldRejectBlankIdentityNumber() {
        assertThrows(
                IllegalArgumentException.class,
                () -> encryptionService.encrypt(" ")
        );
    }

    @Test
    void shouldRejectNullEncryptedValue() {
        assertThrows(
                IllegalArgumentException.class,
                () -> encryptionService.decrypt(null)
        );
    }

    @Test
    void shouldRejectTamperedCiphertext() {
        String encrypted = encryptionService.encrypt("0000000000000");

        byte[] decoded = Base64.getDecoder().decode(encrypted);
        decoded[decoded.length - 1] ^= 1;

        String tampered = Base64.getEncoder()
                .encodeToString(decoded);

        assertThrows(
                IllegalStateException.class,
                () -> encryptionService.decrypt(tampered)
        );
    }

    @Test
    void shouldRejectInvalidKeyLength() {
        String invalidKey = Base64.getEncoder()
                .encodeToString(new byte[16]);

        assertThrows(
                IllegalArgumentException.class,
                () -> new IdentityEncryptionServiceImpl(invalidKey)
        );
    }
}

