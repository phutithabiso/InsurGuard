package org.dolvem.insurguard.DTOs.Response;

import org.dolvem.insurguard.Entity.Enums.MfaMethod;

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
