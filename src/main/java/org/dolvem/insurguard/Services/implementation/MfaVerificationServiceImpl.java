
package org.dolvem.insurguard.Services.implementation;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.dolvem.insurguard.DTOs.Request.MfaVerificationRequest;
import org.dolvem.insurguard.DTOs.Response.MfaVerificationResponse;
import org.dolvem.insurguard.Entity.MfaCredential;
import org.dolvem.insurguard.Entity.MfaLoginChallenge;
import org.dolvem.insurguard.Entity.Enums.MfaMethod;
import org.dolvem.insurguard.Services.MfaLoginChallengeService;
import org.dolvem.insurguard.Services.MfaSecretEncryptionService;
import org.dolvem.insurguard.Services.MfaVerificationService;
import org.dolvem.insurguard.Services.OtpService;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class MfaVerificationServiceImpl implements MfaVerificationService {

    private static final int MAX_FAILED_ATTEMPTS = 5;

    private final MfaSecretEncryptionService encryptionService;
    private final MfaLoginChallengeService challengeService;
    private final TotpServiceImpl totpService;
    private final OtpService otpService;

    public MfaVerificationServiceImpl(
            MfaSecretEncryptionService encryptionService,
            MfaLoginChallengeService challengeService,
            TotpServiceImpl totpService,
            OtpService otpService
    ) {
        this.encryptionService = encryptionService;
        this.challengeService = challengeService;
        this.totpService = totpService;
        this.otpService = otpService;
    }

    @Override
    @Transactional
    public MfaVerificationResponse verifyLoginCode(
            MfaVerificationRequest request
    ) {

        if (request == null
                || request.challengeId() == null
                || request.code() == null
                || !request.code().matches("\\d{6}")) {

            return failedResponse("MFA verification details are invalid");
        }

        UUID challengeId;

        try {
            challengeId = UUID.fromString(request.challengeId());
        } catch (IllegalArgumentException exception) {
            return failedResponse("MFA verification details are invalid");
        }

        MfaLoginChallenge challenge;

        try {
            challenge = challengeService.getMfaValidChallenge(challengeId);
        } catch (EntityNotFoundException exception) {
            return failedResponse("MFA verification challenge is invalid or expired");
        }

        if (challenge.getFailedAttempts() >= MAX_FAILED_ATTEMPTS) {
            return failedResponse("MFA verification attempts exceeded");
        }

        MfaCredential credential = challenge.getMfaCredential();

        if (credential == null || !credential.isEnabled()) {
            challengeService.consumeChallenge(challenge);
            return failedResponse("MFA is not enabled for this account");
        }

        boolean verified;

        try {
            MfaMethod method = credential.getMethod();

            verified = switch (method) {

                case AUTHENTICATE_APP -> verifyAuthenticatorApp(
                        credential,
                        request.code()
                );

                case SMS, EMAIL -> otpService.verifyOtp(
                        request.code(),
                        challenge.getVerificationCodeHash()
                );

                case PASSKEY -> false;
            };

        } catch (RuntimeException exception) {
            challengeService.consumeChallenge(challenge);
            return failedResponse("MFA verification could not be completed");
        }

        if (!verified) {
            challengeService.recordFailedAttempt(challenge);
            return failedResponse("MFA verification code failed");
        }

        credential.setLastUsedAt(Instant.now());

        // Prevent successful challenge reuse.
        challengeService.consumeChallenge(challenge);

        return new MfaVerificationResponse(
                true,
                true,
                "MFA verification successful",
                Instant.now()
        );
    }

    private boolean verifyAuthenticatorApp(
            MfaCredential credential,
            String code
    ) {

        String encryptedSecret = credential.getEncryptedSecret();

        if (encryptedSecret == null || encryptedSecret.isBlank()) {
            return false;
        }

        String secret = encryptionService.decrypt(encryptedSecret);

        return totpService.verifyTotpCode(secret, code);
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
