package org.dolvem.insurguard.Repository;

import jakarta.persistence.Entity;
import jakarta.persistence.LockModeType;
import org.dolvem.insurguard.Entity.MfaLoginChallenge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;


public interface MfaLoginChallengeRepository extends JpaRepository<MfaLoginChallenge, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
               SELECT challenge
               FROM MfaLoginChallenge challenge
               WHERE challege.challengeId =:challengeId
               AND challenge.consumeAt IS NULL
               AND challenge.expiresAt >: now
""")
    Optional<MfaLoginChallenge> findByChallengeForUpdate(
            @Param("challengeId") UUID challengeId,
            @Param("now") Instant now
    );

}
