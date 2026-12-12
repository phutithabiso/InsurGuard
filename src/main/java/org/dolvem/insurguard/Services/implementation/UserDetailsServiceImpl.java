package org.dolvem.insurguard.Services.implementation;

import lombok.NoArgsConstructor;
import org.dolvem.insurguard.Entity.*;
import org.dolvem.insurguard.Entity.Enums.AccountStatus;
import org.dolvem.insurguard.Entity.Enums.CredentialStatus;
import org.dolvem.insurguard.Repository.CustomerCredentialRepository;
import org.dolvem.insurguard.Repository.CustomerRoleRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service

public class UserDetailsServiceImpl implements UserDetailsService {
    private final CustomerCredentialRepository credentialRepository;
    private final CustomerRoleRepository roleRepository;

    public UserDetailsServiceImpl(
            CustomerCredentialRepository credentialRepository,
            CustomerRoleRepository roleRepository) {
        this.credentialRepository = credentialRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        // Validate and normalize the supplied email.
        if (email == null || email.isBlank()) {
            throw new UsernameNotFoundException(
                    "Invalid email or password"
            );
        }

        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

        // Retrieve the customer's login credentials.
        CustomerCredential credential = credentialRepository.findByLoginEmail(normalizedEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Invalid email or password"));

        // Retrieve the associated customer.
        Customer customer = credential.getCustomer();

        if (customer == null) {throw new UsernameNotFoundException("Invalid email or password");
        }

        // Check account and credential status.
        boolean accountActive = customer.getAccountStatus() == AccountStatus.ACTIVE;

        boolean credentialActive = credential.getCredentialStatus() == CredentialStatus.ACTIVE;

        // Retrieve the customer's assigned roles.
        List<CustomerRole> customerRoles = roleRepository.findAllByCustomerCustomerId(
                customer.getCustomerId()
                );

        if (customerRoles.isEmpty()) {throw new UsernameNotFoundException("Invalid email or password");
        }

        // Convert role names into Spring Security roles.
        String[] roles = customerRoles.stream()
                .map(CustomerRole::getRoleName)
                .filter(roleName -> roleName != null)
                .map(Enum::name)
                .toArray(String[]::new);

        if (roles.length == 0) {
            throw new UsernameNotFoundException(
                    "Invalid email or password"
            );
        }


//we are building spring security her for user details
        return  User.withUsername(credential.getLoginEmail())
                .password(credential.getPasswordHash())
                .roles(roles)
                .disabled(!accountActive || !credentialActive)
                .build();
    }
}
