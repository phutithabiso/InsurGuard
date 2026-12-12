package org.dolvem.insurguard.Services.implementation;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

public record PendingAuthentication(UUID customerId,
                                    UUID challengeId,
                                    Instant createdAt,
                                    Instant expiresAt) implements Serializable {
    private static final long serialVersionID = 1L;

    public static PendingAuthentication create(UUID customerId) {
        if (customerId == null) {
            throw new IllegalArgumentException("customerId is Required");
        }
        Instant now = Instant.now();
        return new PendingAuthentication(customerId, null, now, now.plusSeconds(300));
    }

    public boolean isExpired() {
        return expiresAt == null || !expiresAt().isAfter(Instant.now());
    }

    public PendingAuthentication withChallenge(UUID challengeId) {
        if(challengeId == null){
            throw new IllegalArgumentException("MFA challenge ID is required");
        }
        if(isExpired()){
            throw new IllegalStateException("Pending authentication has expired");
        }
        return  new PendingAuthentication(customerId, challengeId,createdAt, expiresAt);
    }
}