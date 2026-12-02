package org.dolvem.insurguard.Services.implementation;

import org.dolvem.insurguard.Entity.AccountStatus;
import org.dolvem.insurguard.Entity.CredentialStatus;
import org.dolvem.insurguard.Entity.CustomerCredential;
import org.dolvem.insurguard.Entity.CustomerRole;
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
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        //normalise email
        String normalizedEmail = email
                .trim()
                .toLowerCase(Locale.ROOT);

        // find customer credential
        CustomerCredential credential = credentialRepository.findByLoginEmail(normalizedEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Invaild email or password"));

        // retrive the customer info
        var customer = credential.getCustomer();

        //create a customer and credential status
        boolean accountActive  = customer.getAccountStatus() == AccountStatus.ACTIVE;
        boolean credentialActive = credential.getCredentialStatus() == CredentialStatus.ACTIVE;

       // Retrive   customer roles
        List<CustomerRole> customerRoles = roleRepository.findAllByCustomerCustomerId(
                customer.getCustomerId());
        if(customerRoles.isEmpty()) {
            throw new UsernameNotFoundException("Customer has no assigned roles");
        }
        String[] roles = customerRoles.stream()
                .map(role -> role.getRoleName().name())
                .toArray(String[]::new);


//we are building spring security her for user details
        return  User.withUsername(credential.getLoginEmail())
                .password(credential.getPasswordHash())
                .roles(roles)
                .disabled(!accountActive || !credentialActive)
                .build();
    }
}
