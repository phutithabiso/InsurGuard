package org.dolvem.insurguard.Services.implementation;

import org.dolvem.insurguard.Services.OtpService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
@Service
public class OtpServicesImpl implements OtpService {
    private static final int OTP_LENGTH = 6;
    private static final String HMAC_ALGORITHM = "HmacSHA256";

    private final SecureRandom random = new SecureRandom();
    private final byte[] otpHashKey;

    public OtpServicesImpl(@Value("${app.security.otp.hash-key}") String otpHashKey) {
        if (otpHashKey == null || otpHashKey.isBlank()) {
            throw new IllegalArgumentException("OTP hash key must be configured");
        }
        this.otpHashKey = otpHashKey.getBytes(StandardCharsets.UTF_8);
        if (this.otpHashKey.length < 32) {
            throw new IllegalArgumentException("OTP hash key must be configured at least 32 characters");
        }
    }

    @Override
    public String generateOtp() {
        int otp = random.nextInt(1_000_000);
        return String.format("%06d", otp);
    }

    @Override
    public String HashOtp(String otp) {
        if (otp == null || !otp.matches("\\d{6}")) {
            throw new IllegalArgumentException("OTP  must contain 6 characters");
        }
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            SecretKeySpec secretKey = new SecretKeySpec(otpHashKey, "HmacSHA256");

            mac.init(secretKey);

            byte[] hash = mac.doFinal(otp.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);

        } catch (Exception e) {
            throw new IllegalArgumentException("Could not securely Hash OTP", e);
        }
    }

    @Override
    public boolean verifyOtp(String otp, String verificationCodeHash) {
        if (otp == null || !otp.matches("\\d{6}")
                || verificationCodeHash == null
                || verificationCodeHash.isBlank()) {
            return false;
        }
        String calculateHash = HashOtp(otp);
        return MessageDigest.isEqual(
                verificationCodeHash.getBytes(),
                calculateHash.getBytes(StandardCharsets.UTF_8));

    }
}