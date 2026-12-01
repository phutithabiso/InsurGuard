package org.dolvem.insurguard.Services;

import org.dolvem.insurguard.Entity.Customer;
import org.dolvem.insurguard.Entity.MfaCredential;
import org.dolvem.insurguard.Entity.MfaLoginChallenge;

import java.util.UUID;

public interface MfaLoginChallengeService {
    MfaLoginChallenge createMfaLoginChallenge(
            MfaLoginChallenge MfaLoginChallenge,
            Customer customer,
            MfaCredential mfaCredential);

    MfaLoginChallenge updateMfaLoginChallenge(UUID challengeId);
    void consumeChallenge(MfaLoginChallenge MfaLoginChallenge);
    void recordFailedAttempt(MfaLoginChallenge challenge);

}
