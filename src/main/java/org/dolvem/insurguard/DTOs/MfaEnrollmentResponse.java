package org.dolvem.insurguard.DTOs;

import org.dolvem.insurguard.Entity.MfaMethod;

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
