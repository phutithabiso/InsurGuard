package org.dolvem.insurguard.Repository;

import jakarta.persistence.LockModeType;
import org.dolvem.insurguard.Entity.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, UUID> {
 
    List<PasswordResetToken> findByCustomerCustomerId(UUID customerId);
    Optional<PasswordResetToken> findByTokenHash(String tokenHash);
    List<PasswordResetToken>findAllByCustomerCustomerIdAndUsedAtIsNull(
            UUID customerId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PasswordResetToken> findByTokenHashAndUsedAtIsNullAndExpiresAtAfter(
            String tokenHash,
            Instant currentTime
    );
    void deleteAllByCustomerCustomerId(UUID customerId);
}
