package org.dolvem.insurguard.Services;

public interface SmsService {
    void sendMfaOtp(String phoneNumber, String otp);
}
