package org.dolvem.insurguard.Services;

import org.dolvem.insurguard.DTOs.AuthenticationResponse;
import org.dolvem.insurguard.DTOs.CustomerLoginRequest;
import org.dolvem.insurguard.Services.implementation.AuthenticationServiceImpl;

public interface AuthenticationService {
   AuthenticationResponse login(CustomerLoginRequest request);
   void logout();
}
