package org.dolvem.insurguard.DTOs;

import java.time.Instant;

public record MfaDisableResponse(
        boolean disabled,
        Instant disableAt,
        String message

) {
}
