package org.dolvem.insurguard.DTOs;

import jakarta.validation.constraints.NotNull;
import org.dolvem.insurguard.Entity.MfaMethod;


public record MfaEnrollmentRequest(
       @NotNull(message = "MFA method is required")
        MfaMethod method
) {
}
