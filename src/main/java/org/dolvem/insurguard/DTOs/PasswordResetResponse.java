package org.dolvem.insurguard.DTOs;

import java.time.Instant;

public record PasswordResetResponse(
        boolean  accepted,
        Instant requestAt,
        String message
) {
}
