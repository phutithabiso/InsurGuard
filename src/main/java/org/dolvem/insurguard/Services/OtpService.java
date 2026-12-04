package org.dolvem.insurguard.Services;

public interface OtpService {
    String generateOtp();
    String HashOtp(String otp);
    boolean verifyOtp(String otp, String verificationCodeHash);
}
