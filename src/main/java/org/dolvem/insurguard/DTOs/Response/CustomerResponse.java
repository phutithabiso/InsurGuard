package org.dolvem.insurguard.DTOs.Response;

import org.dolvem.insurguard.Entity.Enums.AccountStatus;

import java.time.Instant;
import java.util.UUID;

public record CustomerResponse(
        UUID customerId,

        String fullName,

        String email,

        String phoneNumber,

        AccountStatus accountStatus,

        Instant createdAt
) {
}
