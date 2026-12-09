package org.dolvem.insurguard.DTOs.Request;

import jakarta.validation.constraints.NotNull;
import org.dolvem.insurguard.Entity.Enums.MfaMethod;


public record MfaEnrollmentRequest(
       @NotNull(message = "MFA method is required")
        MfaMethod method
) {
}
