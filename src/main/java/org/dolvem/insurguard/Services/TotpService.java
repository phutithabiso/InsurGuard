package org.dolvem.insurguard.Services;

public interface TotpService {
    boolean verifyTotpCode(
            String secret,
            String code
    );
}
