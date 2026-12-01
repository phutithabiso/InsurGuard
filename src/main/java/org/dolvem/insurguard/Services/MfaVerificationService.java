package org.dolvem.insurguard.Services;

import org.dolvem.insurguard.DTOs.MfaVerificationRequest;
import org.dolvem.insurguard.DTOs.MfaVerificationResponse;
import org.dolvem.insurguard.Entity.MfaLoginChallenge;

public interface MfaVerificationService {
    MfaVerificationResponse verifyLoginCode(MfaVerificationRequest request);

}
