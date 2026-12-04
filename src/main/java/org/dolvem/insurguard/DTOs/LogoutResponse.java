package org.dolvem.insurguard.DTOs;

import java.time.Instant;

public record LogoutResponse(
        boolean loggedOut,
        Instant loggedOutAt,
        String message
)  {
}
