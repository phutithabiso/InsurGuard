package org.dolvem.insurguard.Services.implementation;

import org.dolvem.insurguard.Services.EmailService;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService {
    private final JavaMailSender mailSender;

    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void sendMfaOtp(String email, String otp) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Recipient email address is required");
        }
         if(otp == null || !otp.matches("\\d{6}")){
             throw new IllegalArgumentException("A valid six-digits OTP number is required");
         }
         SimpleMailMessage message = new SimpleMailMessage();
         message.setTo(email.trim());
         message.setSubject("InsureGuard - Your verification code");

        message.setText("Hello,\n\n"
                        + "Your InsureGuard verification code is: " + otp
                        + "\n\nEnter this code to complete your sign-in."
                        + "\n\nIf you did not request this code, ignore this email.");

        sendMessage(message);
    }

    @Override
    public void sendEmailVerificationLink(String email, String verificationUrl) {

        if(email == null || email.isBlank()){
            throw  new IllegalArgumentException("Recipient email address is required");
        }
        if( verificationUrl == null || verificationUrl.isBlank() ){
            throw new IllegalArgumentException("Verification URL is required");
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("InsureGuard - Verify your email address");

        message.setText(" Welcome to InsureGuard!\n\n"
        +"Please verify your email address by opening"
        +"the link below:\n\n"
        + verificationUrl
        +"\n\nThis verification link expires in 24 hours."
        +"\n\nIf you did not create an InsureGuard account,"
        +"you can ignore this email");

        sendMessage(message);

    }


    @Override
    public void sendPasswordResetLink(String email, String resetUrl) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Recipient email address is required"
            );
        }

        if (resetUrl == null || resetUrl.isBlank()) {
            throw new IllegalArgumentException(
                    "Password reset URL is required"
            );
        }

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(email.trim());
        message.setSubject("InsureGuard - Password Reset");

        message.setText(
                "Hello,\n\n"
                        + "We received a request to reset your InsureGuard password.\n\n"
                        + "Open the link below to choose a new password:\n\n"
                        + resetUrl
                        + "\n\nThis link expires in 15 minutes and can only be used once."
                        + "\n\nIf you did not request a password reset, ignore this email."
        );

        sendMessage(message);
    }


    private void sendMessage(SimpleMailMessage message) {
        try{
            mailSender.send(message);
        }catch (MailException e){
            throw  new IllegalArgumentException("Unable to send email",e);
        }
    }
}
