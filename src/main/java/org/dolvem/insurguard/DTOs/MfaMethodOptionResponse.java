package org.dolvem.insurguard.DTOs;

import org.dolvem.insurguard.Entity.MfaMethod;

import java.util.UUID;

public record MfaMethodOptionResponse(
        UUID mfaId,
        MfaMethod method,
        String destination

) {
}
