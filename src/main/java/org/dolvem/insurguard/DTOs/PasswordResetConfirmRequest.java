package org.dolvem.insurguard.DTOs;

import jakarta.validation.constraints.NegativeOrZero;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PasswordResetConfirmRequest(
        @NotBlank(message = "Reset token is required")
        String token,

        @NotBlank(message = "New password is required")
        @Size(min = 12, max = 128, message = "Password must contain between 12 and 128 character")
        String newPassword,

        @NotBlank(message = "Password confirmation is Rrquired")
        @Size(min = 12, max = 128, message = "Password confirmation must contain between 12 and 128 character")
        String confirmPassword


) {
}
