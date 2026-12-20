package org.dolvem.insurguard.Controller;

import org.dolvem.insurguard.Services.EmailVerificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1/customers")
@CrossOrigin("http://localhost:5173")
public class EmailVerificationController {

    private final EmailVerificationService emailVerificationService;

    public EmailVerificationController(
            EmailVerificationService emailVerificationService) {
        this.emailVerificationService = emailVerificationService;
    }

    // Safe endpoint: does not consume or activate the verification token.
    @GetMapping("/verify-email")
    public ResponseEntity<String> verificationLanding() {

        return ResponseEntity.ok(
                "Email verification is ready. Submit your token using POST."
        );
    }

    // Only POST can consume the token and activate the account.
    @PostMapping("/verify-email")
    public ResponseEntity<String> verifyEmail(
            @RequestParam("token") String token) {

        emailVerificationService.verifyEmail(token);

        return ResponseEntity.ok(
                "Your email address has been successfully verified."
        );
    }
}

