package org.dolvem.insurguard.Services;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.dolvem.insurguard.DTOs.AuthenticationResponse;
import org.dolvem.insurguard.DTOs.CustomerLoginRequest;
import org.dolvem.insurguard.Services.implementation.AuthenticationServiceImpl;

public interface AuthenticationService {

   AuthenticationResponse login(
           CustomerLoginRequest request,
           HttpServletRequest serverRequest,
           HttpServletResponse serverResponse
   );
   void logout(
           HttpServletRequest servletRequest,
           HttpServletResponse servletResponse
   );
}
