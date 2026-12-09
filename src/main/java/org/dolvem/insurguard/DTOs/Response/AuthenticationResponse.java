package org.dolvem.insurguard.DTOs.Response;

import java.util.List;
import java.util.UUID;

public record AuthenticationResponse(
        boolean authenticated,
        boolean mfaRequired,
        String message,
        CustomerResponse customer,
        UUID challengeId,
        List<MfaMethodOptionResponse> mfaMethods
) {
}
