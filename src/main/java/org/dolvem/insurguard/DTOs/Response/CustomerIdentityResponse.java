package org.dolvem.insurguard.DTOs.Response;

import org.dolvem.insurguard.Entity.Enums.IdentityType;

import java.time.Instant;
import java.util.UUID;

public record CustomerIdentityResponse(

        UUID identityId,

        UUID customerId,

        IdentityType identityType,

        String maskedIdentityNumber,

        String issuingCountry,

        String nationality,

        Instant submittedAt

) {}