package org.dolvem.insurguard.Services;

public interface TotpService {
  public boolean verifyTotpCode(
            String secret,
            String code
    );

}
