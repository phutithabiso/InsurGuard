package org.dolvem.insurguard.Services.implementation;


import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.dolvem.insurguard.DTOs.Request.MfaVerificationRequest;
import org.dolvem.insurguard.DTOs.Response.AuthenticationResponse;
import org.dolvem.insurguard.DTOs.Request.CustomerLoginRequest;
import org.dolvem.insurguard.DTOs.Response.MfaMethodSelectionRequest;
import org.dolvem.insurguard.Services.AuthenticationService;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationServiceImpl implements AuthenticationService {


    @Override
    public AuthenticationResponse login(CustomerLoginRequest request, HttpServletRequest serverRequest, HttpServletResponse serverResponse) {
        return null;
    }

    @Override
    public AuthenticationResponse completeMfaLogin(MfaVerificationRequest request, HttpServletRequest serverRequest, HttpServletResponse serverResponse) {
        return null;
    }

    @Override
    public void logout(HttpServletRequest servletRequest, HttpServletResponse servletResponse) {

    }

    @Override
    public AuthenticationResponse selectMfaMethod(MfaMethodSelectionRequest request, HttpServletRequest serverRequest, HttpServletResponse serverResponse) {
        return null;
    }
}
