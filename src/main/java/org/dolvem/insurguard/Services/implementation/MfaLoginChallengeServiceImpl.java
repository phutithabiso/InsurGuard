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
    public MfaLoginChallenge createMfaLoginChallenge(MfaLoginChallenge MfaLoginChallenge, Customer customer, MfaCredential mfaCredential) {
       if(customer == null || mfaCredential == null) {
           throw  new IllegalArgumentException("Customer and/or mfaCredential are required");
       }
       if(!mfaCredential.isEnabled()){
           throw  new IllegalArgumentException("MfaCredential is disabled");
       }
       Instant now = Instant.now();

       MfaLoginChallenge challenge = new MfaLoginChallenge();
       challenge.setCustomer( customer );
       challenge.setMfaCredential(mfaCredential);
       challenge.setCreateAt(now);
       challenge.setExpiresAt(now.plus(CHALLENGE_TIMEOUT_MILLIS, ChronoUnit.MINUTES));
       challenge.setFailedAttempts(0);
       challenge.setConsumeAt(null);
        return repository.save(challenge);
    }

    @Override
    @Transactional
    public MfaLoginChallenge getMfaValidChallenge(UUID challengeId) {
        return repository
                //obtain the database lock while challenge is processed
                .findByChallengeForUpdate(challengeId,Instant.now())
                .orElseThrow(()-> new EntityNotFoundException("MFA challenge is expired"));


    }

    @Override
    public void consumeChallenge(MfaLoginChallenge challenge) {
        challenge.setConsumeAt(Instant.now());
        repository.save(challenge);
    }

    @Override
    public void recordFailedAttempt(MfaLoginChallenge challenge) {
        int failedAttempts = challenge.getFailedAttempts()+ 1;
        challenge.setFailedAttempts(failedAttempts);
        if(failedAttempts >= MAX_FAILED_ATTEMPTS) {
            challenge.setConsumeAt(Instant.now());
        }
        repository.save(challenge);
    }
}
