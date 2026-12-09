package org.dolvem.insurguard.DTOs.Response;

import java.time.Instant;

public record MfaVerificationResponse(
        boolean verified,
        boolean authenticated,
        String message,
        Instant verifiedAt
) {
}
