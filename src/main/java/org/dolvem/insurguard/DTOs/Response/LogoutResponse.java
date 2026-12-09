package org.dolvem.insurguard.DTOs.Response;

import java.time.Instant;

public record LogoutResponse(
        boolean loggedOut,
        Instant loggedOutAt,
        String message
)  {
}
