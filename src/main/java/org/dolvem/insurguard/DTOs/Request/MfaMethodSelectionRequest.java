package org.dolvem.insurguard.DTOs.Request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record MfaMethodSelectionRequest(
        @NotNull(message = "MFA credential ID is required")
        UUID mfaId
) {
}
