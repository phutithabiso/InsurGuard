package org.dolvem.insurguard.Services.implementation;

import jakarta.persistence.EntityNotFoundException;
import org.dolvem.insurguard.Entity.Customer;
import org.dolvem.insurguard.Entity.MfaCredential;
import org.dolvem.insurguard.Entity.MfaLoginChallenge;
import org.dolvem.insurguard.Repository.MfaLoginChallengeRepository;
import org.dolvem.insurguard.Services.MfaLoginChallengeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.UUID;
/*
We will enforce a maximum of 5 failed MFA attempts.
After the fifth failure, the challenge must be consumed so it cannot be reused.
We will also give each challenge a short lifetime, such as 5 minutes.
These rules will be implemented in the service implementation, not in the repository.
*/

@Service
public class MfaLoginChallengeServiceImpl  implements MfaLoginChallengeService {
   // customer gets five failed verification attempts before the challenge is consumed
    private static final int MAX_FAILED_ATTEMPTS = 5;
    //A challenge expires five minutes after creation.
    private static final long CHALLENGE_TIMEOUT_MILLIS = 5;

    private final MfaLoginChallengeRepository repository;

    public MfaLoginChallengeServiceImpl(MfaLoginChallengeRepository repository) {

        this.repository = repository;
    }

    @Override
    @Transactional
    public MfaLoginChallenge createMfaLoginChallenge(
            Customer customer,
            MfaCredential mfaCredential
    ) {
        if (customer == null || mfaCredential == null) {
            throw new IllegalArgumentException(
                    "Customer and MFA credential are required"
            );
        }

        if (customer.getCustomerId() == null
                || mfaCredential.getCustomer() == null
                || !Objects.equals(
                customer.getCustomerId(),
                mfaCredential.getCustomer().getCustomerId()
        )) {
            throw new IllegalArgumentException(
                    "MFA credential does not belong to this customer"
            );
        }

        if (!mfaCredential.isEnabled()) {
            throw new IllegalArgumentException(
                    "MFA credential is not enabled"
            );
        }

        Instant now = Instant.now();

        MfaLoginChallenge challenge = new MfaLoginChallenge();
        challenge.setCustomer(customer);
        challenge.setMfaCredential(mfaCredential);
        challenge.setCreateAt(now);
        challenge.setExpiresAt(
                now.plus( CHALLENGE_TIMEOUT_MILLIS, ChronoUnit.MINUTES)
        );
        challenge.setFailedAttempts(0);
        challenge.setConsumeAt(null);

        return repository.save(challenge);
    }


    @Override
    @Transactional
    public MfaLoginChallenge getMfaValidChallenge(UUID challengeId) {
        if(challengeId == null) {
            throw  new IllegalArgumentException("MFA challenge ID is required");
        }
        return repository
                //obtain the database lock while challenge is processed
                .findByChallengeForUpdate(challengeId,Instant.now())
                .orElseThrow(()-> new EntityNotFoundException("MFA challenge is expired"));


    }

    @Override
    public void consumeChallenge(MfaLoginChallenge challenge) {
        validateChallenge(challenge);
        if (challenge.getConsumeAt() == null) {
            challenge.setConsumeAt(Instant.now());
            repository.save(challenge);
        }
    }

    private void validateChallenge(MfaLoginChallenge challenge) {
        if (challenge == null || challenge.getChallengeId() == null) {
            throw  new IllegalArgumentException("A valid MFA challenge id required");
        }
        if(challenge.getConsumeAt() != null) {
            throw  new IllegalArgumentException("MFA challenge has already been consumed ");

        }
        if(challenge.getExpiresAt() == null ||
                !challenge.getExpiresAt().isAfter(Instant.now())) {
            throw  new IllegalArgumentException("MFA challenge has expired");
        }
    }

    @Override
    public void recordFailedAttempt(MfaLoginChallenge challenge) {
        validateChallenge(challenge);

        if (challenge.getFailedAttempts() >= MAX_FAILED_ATTEMPTS) {
            challenge.setConsumeAt(Instant.now());
            repository.save(challenge);
            return;
        }
        int updateAttempts = challenge.getFailedAttempts()+ 1;
        challenge.setFailedAttempts(updateAttempts);

        if(updateAttempts >= MAX_FAILED_ATTEMPTS) {
            challenge.setConsumeAt(Instant.now());
        }
        repository.save(challenge);
    }
}
