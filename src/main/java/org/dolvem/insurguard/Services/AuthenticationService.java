package org.dolvem.insurguard.Services;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.dolvem.insurguard.DTOs.Request.MfaVerificationRequest;
import org.dolvem.insurguard.DTOs.Response.AuthenticationResponse;
import org.dolvem.insurguard.DTOs.Request.CustomerLoginRequest;
import org.dolvem.insurguard.DTOs.Response.MfaMethodSelectionRequest;

public interface AuthenticationService {

   AuthenticationResponse login(
           CustomerLoginRequest request,
           HttpServletRequest serverRequest,
           HttpServletResponse serverResponse
   );

   AuthenticationResponse selectMfaMethod(
           MfaMethodSelectionRequest request,
           HttpServletRequest serverRequest,
           HttpServletResponse serverResponse
   );

   AuthenticationResponse completeMfaLogin(
           MfaVerificationRequest request,
           HttpServletRequest serverRequest,
           HttpServletResponse serverResponse
   );

   void logout(
           HttpServletRequest servletRequest,
           HttpServletResponse servletResponse
   );
}
