package org.dolvem.insurguard.Services;

public interface EmailService {
   void sendMfaOtp(String  email, String otp);
   void sendEmailVerificationLink(String email, String verificationUrl);
   void sendPasswordResetLink(String email, String resetUrl);
}
