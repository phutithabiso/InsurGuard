package org.dolvem.insurguard.Services;

public interface OtpServices {
    String generateOtp();
    String HashOtp(String otp);
    String verifyOtp(String otp, String verificationCodeHash);
}
