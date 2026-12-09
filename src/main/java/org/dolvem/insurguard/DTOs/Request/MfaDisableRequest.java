package org.dolvem.insurguard.DTOs.Request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record MfaDisableRequest(
        @NotBlank(message = "Password is required")
        String currentPassword,

        @NotBlank(message = "MFA verification code is required")
        @Pattern(regexp = "^[0-9]{6}$", message = " MFA code must contain exactly 6 digits")
        String code
) {
}
