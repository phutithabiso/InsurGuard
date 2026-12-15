package org.dolvem.insurguard.DTOs.Request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CustomerProfileUpdateRequest(
        @NotBlank(message = "Full name is required")
        @Size(max = 120, message = "Full name cannot exceed 120 characters")
        String fullName,

        LocalDate dateOfBirth,

        @Size(max = 30, message = "Gender cannot exceed 30 characters")
        String gender,

        @Pattern(regexp = "^\\+?[0-9\\s()-]{7,20}$", message = "Please provide a valid phone number")
        String phoneNumber,

        @Size(max = 20)
        String alternativePhone,

        @Size(max = 255)
        String streetAddress,

        @Size(max = 100)
        String suburb,

        @Size(max = 100)
        String city,

        @Size(max = 100)
        String province,

        @Size(max = 20)
        String postalCode,

        @Size(max = 100)
        String country


) {

}
