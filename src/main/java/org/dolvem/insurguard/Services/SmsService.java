package org.dolvem.insurguard.Services;

public interface SmsService {
    void sendMfaOtp(String sms, String otp);
}
