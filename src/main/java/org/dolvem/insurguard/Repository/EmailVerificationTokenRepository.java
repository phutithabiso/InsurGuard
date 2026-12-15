
package org.dolvem.insurguard.Repository;

import org.dolvem.insurguard.Entity.CustomerCredential;
import org.dolvem.insurguard.Entity.EmailVerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, java.util.UUID> {

    Optional<EmailVerificationToken> findByTokenHash(String tokenHash);

    void deleteAllByCustomerCredential(
            CustomerCredential customerCredential
    );

    long deleteByExpiresAtBefore(Instant now);
}
