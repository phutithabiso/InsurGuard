package org.dolvem.insurguard.Services;

import org.dolvem.insurguard.Entity.CustomerCredential;

public interface EmailVerificationService {
    void sendVerificationEmail(CustomerCredential customerCredential);

    void verifyEmail(String rawToken);
}
