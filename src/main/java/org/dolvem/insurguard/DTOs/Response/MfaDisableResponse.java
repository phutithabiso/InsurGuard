package org.dolvem.insurguard.DTOs.Response;

import java.time.Instant;

public record MfaDisableResponse(
        boolean disabled,
        Instant disableAt,
        String message

) {
}
