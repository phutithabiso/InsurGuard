package org.dolvem.insurguard.DTOs.Response;

import org.dolvem.insurguard.Entity.Enums.MfaMethod;

import java.util.UUID;

public record MfaMethodOptionResponse(
        UUID mfaId,
        MfaMethod method,
        String destination

) {
}
