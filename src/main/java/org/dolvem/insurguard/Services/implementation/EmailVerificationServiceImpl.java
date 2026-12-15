package org.dolvem.insurguard.Services.implementation;

import org.dolvem.insurguard.Entity.CustomerCredential;
import org.dolvem.insurguard.Repository.EmailVerificationTokenRepository;
import org.dolvem.insurguard.Services.EmailService;
import org.dolvem.insurguard.Services.EmailVerificationTokenService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmailVerificationServiceImpl implements EmailVerificationTokenService {


    @Override
    public void senderVerificationEmail(CustomerCredential customerCredential) {

    }

    @Override
    public void verifyEmail(String rawToken) {

    }
}
