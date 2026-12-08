package org.dolvem.insurguard.Services;

public interface EmailService {
   void sendMfaOtp(String  email, String otp);
}
