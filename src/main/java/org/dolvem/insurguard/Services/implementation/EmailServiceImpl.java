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
         if( email == null | email.isBlank() ){
             throw new IllegalArgumentException("Recipient email address is required");

         }
         if(otp == null || !otp.matches("\\d{6}")){
             throw new IllegalArgumentException("A vaild six-digits OTP number is required");
         }
         SimpleMailMessage message = new SimpleMailMessage();
         message.setTo(email);
         message.setSubject("InsureGuard - Your verification code");

        message.setText("Hello,\n\n"
                +" Your InsureGuard verification code is:" + otp + "\n\n"
                +" Enter this code to complete your sign");
        try{
            mailSender.send(message);
    } catch (MailException e) {
            throw new IllegalArgumentException("Unable to deliver the verification email");
        }
    }
}
