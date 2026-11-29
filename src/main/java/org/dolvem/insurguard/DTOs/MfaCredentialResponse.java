package org.dolvem.insurguard.DTOs;

import org.dolvem.insurguard.Entity.MfaMethod;

import java.time.Instant;
import java.util.UUID;

public record MfaCredentialResponse(
        UUID mfaId,
        MfaMethod method,
        boolean enabled,
        Instant enableAt,
        Instant lastUsedAt
) {
}
