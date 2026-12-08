package org.dolvem.insurguard.Services;

import org.dolvem.insurguard.Entity.CustomerCredential;
import org.dolvem.insurguard.Entity.MfaLoginChallenge;

public interface MfaOtpDeliveryService {
    void sendOtp(
            MfaLoginChallenge challenge,
            CustomerCredential customerCredential);
}
