package org.dolvem.insurguard.Services.implementation;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

public record PendingAuthentication(UUID customerId,
                                    Instant createdAt,
                                    Instant expiresAt) implements Serializable {
private static final long serialVersionID = 1L;
public static PendingAuthentication create(UUID customerId){
    if(customerId == null){
        throw new IllegalArgumentException("customerId is Required");
    }
    Instant now = Instant.now();
    return new PendingAuthentication(customerId,now,now.plusSeconds(300));
}
public boolean isExpired(){
    return expiresAt.isAfter(Instant.now());
}

}
