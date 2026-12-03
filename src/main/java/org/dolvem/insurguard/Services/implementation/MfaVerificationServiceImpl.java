package org.dolvem.insurguard.Services.implementation;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.dolvem.insurguard.DTOs.MfaVerificationRequest;
import org.dolvem.insurguard.DTOs.MfaVerificationResponse;
import org.dolvem.insurguard.Entity.MfaCredential;
import org.dolvem.insurguard.Entity.MfaLoginChallenge;
import org.dolvem.insurguard.Services.MfaLoginChallengeService;
import org.dolvem.insurguard.Services.MfaSecretEncryptionService;
import org.dolvem.insurguard.Services.MfaVerificationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

@Service

public class MfaVerificationServiceImpl  implements MfaVerificationService {
 private final MfaSecretEncryptionService encryptionService;
 private final MfaLoginChallengeService challengeService;
 private final TotpServiceImpl totpService;
    private static final int MAX_FAILED_ATTEMPTS = 5;

    public MfaVerificationServiceImpl(MfaSecretEncryptionService encryptionService,
                                      MfaLoginChallengeService challengeService,
                                      TotpServiceImpl totpService) {
        this.encryptionService = encryptionService;
        this.challengeService = challengeService;
        this.totpService = totpService;
    }
    


    @Override
    @Transactional
    public MfaVerificationResponse verifyLoginCode(MfaVerificationRequest request) {

        if (request == null ||
                request.challengeId() == null ||
                request.code() == null) {
            return failedResponse("MFA verification details are required");
        }
        UUID challengedId;
        try {
            challengedId = UUID.fromString(request.challengeId());
        }catch(IllegalArgumentException e) {
            return failedResponse("MFA verification details are invalid");
        }
        MfaLoginChallenge c;

        try {
           c = challengeService.getMfaValidChallenge(challengedId);
        }catch(EntityNotFoundException e) {
            return  failedResponse("MFA verification details not found");

        }
        if(c.getFailedAttempts()==MAX_FAILED_ATTEMPTS) {
            return failedResponse("MFA verification attempts exceeded");
        }
        MfaCredential cred = c.getMfaCredential();
        if(cred == null || ! cred.isEnabled()) {
            challengeService.consumeChallenge(c);
            return failedResponse("MFA is not enabled for this account");
        }
        if(cred.getEncryptedSecret() == null ||
                cred.getEncryptedSecret().isBlank()) {
            challengeService.consumeChallenge(c);
            return failedResponse("MFA credential is unavailable");
        }
        //Decrypt the customer's TOTP secret
        String secret = encryptionService.decrypt(cred.getEncryptedSecret());

        // verify the six-digit authenticator code
        boolean verified = totpService.verifyTotpCode(secret, request.code());

        if(!verified) {
            challengeService.recordFailedAttempt(c);
            return failedResponse("MFA verification code failed");
        }

        // update the last successfully MFA usage.
        cred.setLastUsedAt(Instant.now());

        return  new MfaVerificationResponse(
                true,
                true,
                "MFA verification Successful",
                Instant.now()
        );

    }

    private MfaVerificationResponse failedResponse(String message) {
        return new MfaVerificationResponse(
                false,
                false,
                message,
                null

        );
    }
}
