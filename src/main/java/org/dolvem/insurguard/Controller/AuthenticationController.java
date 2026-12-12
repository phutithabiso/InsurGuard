package org.dolvem.insurguard.Controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.dolvem.insurguard.DTOs.Request.CustomerLoginRequest;
import org.dolvem.insurguard.DTOs.Request.MfaMethodSelectionRequest;
import org.dolvem.insurguard.DTOs.Request.MfaVerificationRequest;
import org.dolvem.insurguard.DTOs.Response.AuthenticationResponse;
import org.dolvem.insurguard.DTOs.Response.MfaVerificationResponse;
import org.dolvem.insurguard.Services.AuthenticationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")

public class AuthenticationController {
    private final AuthenticationService authenticationService;

    public AuthenticationController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(
            @Valid @RequestBody CustomerLoginRequest request,
            HttpServletRequest servletRequest,
            HttpServletResponse servletResponse
    ){
        return ResponseEntity.ok(
                authenticationService.login(
                        request,
                        servletRequest,
                        servletResponse
        )
        );
    }
    @PostMapping("/mfa/select")
    public ResponseEntity<AuthenticationResponse> selectMFA(
            @Valid @RequestBody MfaMethodSelectionRequest request,
            HttpServletRequest servletRequest,
            HttpServletResponse servletResponse
            ){
        return ResponseEntity.ok(
                authenticationService.selectMfaMethod(
                        request,
                        servletRequest,
                        servletResponse)
        );
    }
    @PostMapping("/mfa/verify")
    public ResponseEntity<AuthenticationResponse> verifyMFA(
            @Valid @RequestBody MfaVerificationRequest request,
            HttpServletRequest servletRequest,
            HttpServletResponse servletResponse
            ){
        return ResponseEntity.ok(
                authenticationService.completeMfaLogin(
                        request,
                        servletRequest,
                        servletResponse
                )
        );
    }
    @PostMapping("/logout")
    public ResponseEntity<AuthenticationResponse> logout(
            HttpServletRequest servletRequest,
            HttpServletResponse servletResponse
    ){
        authenticationService.logout(servletRequest, servletResponse);
        return  ResponseEntity.noContent().build();
    }

}
