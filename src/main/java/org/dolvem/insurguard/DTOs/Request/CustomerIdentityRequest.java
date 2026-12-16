package org.dolvem.insurguard.DTOs.Request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.dolvem.insurguard.Entity.Enums.IdentityType;

public record CustomerIdentityRequest(

        @NotNull(message = "Identity type is required")
        IdentityType identityType,

        @NotBlank(message = "Identity number is required")
        @Size(max = 100, message = "Identity number cannot exceed 100 characters")
        String identityNumber,

        @NotBlank(message = "Issuing country is required")
        @Size(max = 100, message = "Issuing country cannot exceed 100 characters")
        String issuingCountry,

        @NotBlank(message = "Nationality is required")
        @Size(max = 100, message = "Nationality cannot exceed 100 characters")
        String nationality

) {}