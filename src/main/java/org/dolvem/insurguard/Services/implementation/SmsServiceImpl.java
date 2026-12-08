package org.dolvem.insurguard.Services.implementation;

import org.dolvem.insurguard.Services.SmsService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.logging.Logger;
@Service
@Profile("dev")
public class SmsServiceImpl implements SmsService {
    private static final Logger logger =
            Logger.getLogger(String.valueOf(SmsServiceImpl.class));

    @Override
    public void sendMfaOtp(String phoneNumber, String otp) {
        if(phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException("Phone number  is required");
        }
        if(otp == null || otp.matches("\\d{6}")){
            throw new IllegalArgumentException(" A valid Otp number is required");
        }
        logger.info("INSURGUARD SIMULATED SMS SERVICE");
        logger.info("Recipient: " + phoneNumber);
        logger.info("Verification code: {} " + otp);
        logger.info("This is a development simulation.No SMS was sent");
    }
}
