package org.dolvem.insurguard.DTOs.Response;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record MfaMethodSelectionRequest(
        @NotNull(message = "MFA credential ID is required")
        UUID mfaId
) {
}
