package org.dolvem.insurguard.Services.implementation;


import org.dolvem.insurguard.DTOs.AuthenticationResponse;
import org.dolvem.insurguard.DTOs.CustomerLoginRequest;
import org.dolvem.insurguard.Services.AuthenticationService;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationServiceImpl implements AuthenticationService {

    @Override
    public AuthenticationResponse login(CustomerLoginRequest request)
    {
        return null;
    }

    @Override
    public void logout() {

    }
}
