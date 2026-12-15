package org.dolvem.insurguard.DTOs.Request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CustomerRegistrationRequest(
        @NotBlank(message = "Full name is required")
        @Size(max = 120, message = "Full name cannot exceed 120 characters")
        String fullName,

        LocalDate dateOfBirth,

        @Size(max = 30, message = "Gender cannot exceed 30 characters")
        String gender,

        @NotBlank(message = "Email address is required")
        @Email(message = "Please provide a valid email address")
        @Size(max = 254, message = "Email cannot exceed 254 characters")
        String email,

        @NotBlank(message = "Phone number is required")
        @Size(max = 20, message = "Phone number cannot exceed 20 characters")
        @Pattern(
                regexp = "^\\+?[0-9\\s()-]{7,20}$",
                message = "Enter a valid phone number"
        )
        String phoneNumber,

        @Size(max = 20, message = "Phone number cannot exceed 20 characters")
        @Pattern(
                regexp = "^\\+?[0-9\\s()-]{7,20}$",
                message = "Enter a valid phone number"
        )
        String alternativePhone,

        // Residential address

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
        String country,

        @NotBlank(message = "Password is required")
        @Size(min = 12, max = 128,
                message = "Password must contain between 12 and 128 characters")
        String password

) {
}
