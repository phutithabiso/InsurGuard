package org.dolvem.insurguard.Services;

import org.dolvem.insurguard.DTOs.Request.MfaVerificationRequest;
import org.dolvem.insurguard.DTOs.Response.MfaVerificationResponse;

public interface MfaVerificationService {
    MfaVerificationResponse verifyLoginCode(MfaVerificationRequest request);

}
