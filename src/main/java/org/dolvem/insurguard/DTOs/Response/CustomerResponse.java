package org.dolvem.insurguard.DTOs.Response;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.dolvem.insurguard.Entity.Enums.AccountStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record CustomerResponse(
        UUID customerId,
        String fullName,
        LocalDate dateOfBirth,
        String gender,
        String email,
        String phoneNumber,
        String alternativePhone,
        String streetAddress,
        String suburb,
        String city,
        String province,
        String postalCode,
        String country,
        AccountStatus accountStatus,
        Instant createdAt,
        Instant updatedAt
) {
 }

