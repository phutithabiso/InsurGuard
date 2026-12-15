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


    }
    private void sendMessage(SimpleMailMessage message) {
        try{
            mailSender.send(message);
        }catch (MailException e){
            throw  new IllegalArgumentException("Unable to send email",e);
        }
    }
}
