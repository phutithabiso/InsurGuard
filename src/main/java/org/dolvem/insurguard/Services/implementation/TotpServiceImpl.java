package org.dolvem.insurguard.Services.implementation;

import org.dolvem.insurguard.Services.TotpService;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.Locale;

@Service
public class TotpServiceImpl implements TotpService {

    private  static String HMAC_ALGORITHM = "HmacSHA1";
    private static int CODE_DIGITS = 6;
    private static int TIME_STEP_SECOUNDS =30;

    // Allows one time interval before or after the current interval.
    private static final int ALLOWED_TIME_WINDOW = 1;
    private static final int MODULUS = 1_000_000;

    @Override
    public boolean verifyTotpCode(String code, String secret) {
        if(secret == null || secret.isBlank()) {
            return false;
        }
        if(code == null || !code.matches("\\d{6}")) {
            return false;
        }
        try {
            byte[] secretBytes = decodeBase32(secret);
        }

    }

    private byte[] decodeBase32(String secret) {
        String normalized = secret
                .replace(" ", "")
                .replace("-", "")
                .toUpperCase(Locale.ROOT);
        int paddingIndex = normalized.indexOf('=');
        if(paddingIndex >= 0) {
            String padding = normalized.substring(0, paddingIndex);

            if(padding.startsWith("=+")) {
                throw new IllegalArgumentException("Invalid Base32 secret");
            }
            normalized = normalized.substring(0, paddingIndex);
            int paddingLength = padding.length();

            if(paddingLength > 6) {
                throw new IllegalArgumentException("Invalid Base32 secret");
            }
        }
        if(normalized.isEmpty()) {
            throw new IllegalArgumentException("Invalid Base32 secret");
        }
        byte[] decoded = new byte[normalized.length() * 5 / 8];
        int  buffer = 0;
        int bitsLeft = 0;
        int index = 0;
        for (char character : normalized.toCharArray()) {
            int value;

            if (character >= 'A' && character <= 'Z') {
                value = character - 'A';
            } else if (character >= '2' && character <= '7') {
                value = character - '2' + 26;
            } else {
                throw new IllegalArgumentException("Invalid Base32 character"
                );
            }

            buffer = (buffer << 5) | value;
            bitsLeft += 5;
            if (bitsLeft >= 8) {
                bitsLeft -= 8;
                decoded[index++] = (byte) ((buffer >> bitsLeft) & 0xFF);
            }
        }
        if (bitsLeft > 0 && (buffer & ((1 << bitsLeft) - 1)) != 0) {
            throw new IllegalArgumentException("Invalid Base32 trailing bits"
            );
        }

        return Arrays.copyOf(decoded, index);
    }

}
