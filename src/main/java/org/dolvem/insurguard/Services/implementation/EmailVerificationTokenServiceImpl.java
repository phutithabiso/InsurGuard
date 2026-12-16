package org.dolvem.insurguard.Services.implementation;

import org.dolvem.insurguard.Services.EmailVerificationTokenService;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
@Service
public class EmailVerificationTokenServiceImpl  implements EmailVerificationTokenService {
    private static final int TOKEN_BYTE_LENGTH = 32;
    private static final SecureRandom random = new SecureRandom();
    @Override
    public String generateRawToken() {
        byte[] random_Bytes = new byte[TOKEN_BYTE_LENGTH];
        random.nextBytes(random_Bytes);
        return Base64.getEncoder()
                .withoutPadding()
                .encodeToString(random_Bytes);
    }

    @Override
    public String hashToken(String rawToken) {
        if(rawToken == null || rawToken.isBlank()){
            throw  new IllegalArgumentException("Verification token is required");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));

        return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm is unavailable");
        }
    }
}
