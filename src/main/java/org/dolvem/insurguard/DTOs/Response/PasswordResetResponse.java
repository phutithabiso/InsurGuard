package org.dolvem.insurguard.DTOs.Response;

import java.time.Instant;

public record PasswordResetResponse(
        boolean  accepted,
        Instant requestAt,
        String message
) {
}
