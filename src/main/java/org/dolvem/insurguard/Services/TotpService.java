package org.dolvem.insurguard.Services;

public interface TotpService {
    boolean verifyTotpCode(
            String code,
            String secret
    );
}
