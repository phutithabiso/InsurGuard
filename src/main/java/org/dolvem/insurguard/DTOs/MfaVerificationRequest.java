package org.dolvem.insurguard.DTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.util.UUID;

public record MfaVerificationRequest(
        @NotBlank(message = "Verlidation code is required")
        @Pattern(regexp = "^[0-9]{6}$",message = "Validation code must contain exactly 6 digits")
        String  code,
        @NotBlank(message = "Anthentication challenge is required")
        String challengeId

) {
}
