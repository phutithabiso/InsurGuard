package org.dolvem.insurguard.Services;

import org.dolvem.insurguard.DTOs.Request.PasswordResetConfirmRequest;
import org.dolvem.insurguard.DTOs.Request.PasswordResetRequest;
import org.dolvem.insurguard.DTOs.Response.PasswordResetResponse;

public interface PasswordResetService {
    PasswordResetResponse requestPasswordReset(
            PasswordResetRequest request
    );

    PasswordResetResponse confirmPasswordReset(
            PasswordResetConfirmRequest request
    );
}

