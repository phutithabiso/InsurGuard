package org.dolvem.insurguard.DTOs.Response;

import org.dolvem.insurguard.Entity.Enums.MfaMethod;

import java.time.Instant;
import java.util.UUID;

public record MfaEnrollmentResponse(
        UUID mfaId,
        MfaMethod method,
        String setupUri,
        Instant expiresAt,
        boolean verificationRequired,
        String message

) {
}
