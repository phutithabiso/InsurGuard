package org.dolvem.insurguard.DTOs;

public record AuthenticationResponse(
        boolean authenticated,
        boolean mfaRequired,
        String message,
        CustomerResponse customer
) {
}
