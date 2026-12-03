package org.dolvem.insurguard.Services.implementation;

import org.dolvem.insurguard.Services.TotpService;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Instant;
import java.util.Arrays;
import java.util.Base64;
import java.util.Locale;

@Service
public class TotpServiceImpl implements TotpService {

    private static final String HMAC_ALGORITHM = "HmacSHA1";
    private static final int CODE_DIGITS = 6;
    private static final int TIME_STEP_SECONDS = 30;


    // Allows one time interval before or after the current interval.
    private static final int ALLOWED_TIME_WINDOW = 1;
    private static final int MODULUS = 1_000_000;

    private final Clock clock;

    public TotpServiceImpl() {
        this(Clock.systemUTC());
    }

    public TotpServiceImpl(Clock clock) {
        this.clock = clock;
    }
    @Override
    public boolean verifyTotpCode(String code, String secret) {
        if (secret == null || secret.isBlank()) {
            return false;
        }
        if (code == null || !code.matches("\\d{6}")) {
            return false;
        }
        try {
            byte[] secretBytes = decodeBase32(secret);
            clock.instant();
            long currentCounter = clock.instant().getEpochSecond() / TIME_STEP_SECONDS;

            for (int window = -ALLOWED_TIME_WINDOW; window <= ALLOWED_TIME_WINDOW; window++) {
                String expectedCode = generateCode(
                        secretBytes, currentCounter + window);

                boolean matches = MessageDigest.isEqual(
                        expectedCode.getBytes(
                                java.nio.charset.StandardCharsets.US_ASCII),
                        code.getBytes(
                                java.nio.charset.StandardCharsets.US_ASCII));
                if (matches) {
                    return true;
                }
            }
            return false;
        } catch (GeneralSecurityException e) {
            throw new RuntimeException(e);
        }

    }

    private String generateCode(byte[] secretBytes, long counter)
    throws GeneralSecurityException {
        Mac mac = Mac.getInstance(HMAC_ALGORITHM);
        SecretKeySpec key = new SecretKeySpec(secretBytes, HMAC_ALGORITHM);
        mac.init(key);

        byte[] counterBytes = ByteBuffer.allocate(Long.BYTES).putLong(counter).array();
        byte[] hash = mac.doFinal(counterBytes);

        int offset = hash[hash.length - 1] & 0xf;
        int binaryCode =
                ((hash[offset] & 0x7F) << 24)
                | ((hash[offset + 1] & 0xFF) << 16)
                | ((hash[offset + 2] & 0xFF) << 8)
                | (hash[offset + 3] & 0xFF);
        int otp = binaryCode % MODULUS;
        return String.format(
                Locale.ROOT,
                "%0" + CODE_DIGITS + "d",
                otp
        );
    }

    private byte[] decodeBase32(String secret) {
        String normalized = secret
                .replace(" ", "")
                .replace("-", "")
                .toUpperCase(Locale.ROOT);

        // Validate Base32 padding.
        int paddingIndex = normalized.indexOf('=');

        if (paddingIndex >= 0) {

            String actualPadding = normalized.substring(paddingIndex);

            // Padding must contain only '=' characters.
            if (!actualPadding.matches("=+")) {
                throw new IllegalArgumentException("Invalid Base32 padding");
            }

            // Remove padding before decoding.
            normalized = normalized.substring(0, paddingIndex);

            // Base32 padding can contain at most six '=' characters.
            if (actualPadding.length() > 6) {
                throw new IllegalArgumentException("Invalid Base32 padding");
            }
        }

        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("Base32 secret cannot be empty");
        }

        byte[] decoded = new byte[normalized.length() * 5 / 8];

        int buffer = 0;
        int bitsLeft = 0;
        int index = 0;

        for (char character : normalized.toCharArray()) {

            int value;

            if (character >= 'A' && character <= 'Z') {
                value = character - 'A';
            } else if (character >= '2' && character <= '7') {
                value = character - '2' + 26;
            } else {
                throw new IllegalArgumentException("Invalid Base32 character");
            }

            buffer = (buffer << 5) | value;
            bitsLeft += 5;

            if (bitsLeft >= 8) {
                bitsLeft -= 8;
                decoded[index++] = (byte) ((buffer >> bitsLeft) & 0xFF);
            }
        }

        if (bitsLeft > 0 && (buffer & ((1 << bitsLeft) - 1)) != 0) {
            throw new IllegalArgumentException("Invalid Base32 trailing bits");
        }

        return Arrays.copyOf(decoded, index);
    }

}
