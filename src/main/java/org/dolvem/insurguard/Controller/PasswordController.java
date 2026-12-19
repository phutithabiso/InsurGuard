package org.dolvem.insurguard.Controller;

import jakarta.validation.Valid;
import org.dolvem.insurguard.DTOs.Request.PasswordResetConfirmRequest;
import org.dolvem.insurguard.DTOs.Request.PasswordResetRequest;
import org.dolvem.insurguard.DTOs.Response.PasswordResetResponse;
import org.dolvem.insurguard.Services.PasswordResetService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth/password")
public class PasswordController {

    private final PasswordResetService passwordResetService;

    public PasswordController(
            PasswordResetService passwordResetService
    ) {
        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/forgot")
    public ResponseEntity<PasswordResetResponse> requestPasswordReset(
            @Valid @RequestBody PasswordResetRequest request
    ) {
        PasswordResetResponse response =
                passwordResetService.requestPasswordReset(request);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/reset")
    public ResponseEntity<PasswordResetResponse> confirmPasswordReset(
            @Valid @RequestBody PasswordResetConfirmRequest request
    ) {
        PasswordResetResponse response =
                passwordResetService.confirmPasswordReset(request);

        return ResponseEntity.ok(response);
    }
}
