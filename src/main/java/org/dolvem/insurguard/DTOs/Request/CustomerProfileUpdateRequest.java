package org.dolvem.insurguard.DTOs.Request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CustomerProfileUpdateRequest(
        @NotBlank(message = "Full name is required")
        @Size(max = 120, message = "Full name cannot exceed 120 characters")
        String fullName,

        @Pattern(regexp = "^\\+?[0-9\\s()-]{7,20}$", message = "Please provide a valid phone number")
        String phoneNumber
) {
}
