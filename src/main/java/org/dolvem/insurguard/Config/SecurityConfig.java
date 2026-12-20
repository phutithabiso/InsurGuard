
package org.dolvem.insurguard.Config;

import org.dolvem.insurguard.Services.implementation.UserDetailsServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

@Configuration
public class SecurityConfig {

    // Password hashing using Argon2.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();
    }

    // Authenticate users using stored credentials.
    @Bean
    public DaoAuthenticationProvider daoAuthenticationProvider(
            UserDetailsServiceImpl userDetailsService,
            PasswordEncoder passwordEncoder
    ) {
        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    // Authentication infrastructure.
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration
    ) throws Exception {
        return configuration.getAuthenticationManager();
    }

    // Persist authenticated users in HTTP sessions.
    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    // Main application security configuration.
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            SecurityContextRepository securityContextRepository
    ) throws Exception {

        http
                // CSRF protection disabled for the current API configuration.
                .csrf(csrf -> csrf.disable())

                // Request authorization rules.
                .authorizeHttpRequests(auth -> auth

                        // PUBLIC: Customer registration.
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/customers/register"
                        ).permitAll()

                        // PUBLIC: Authentication endpoints.
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/auth/login",
                                "/api/v1/auth/mfa/select",
                                "/api/v1/auth/mfa/verify",
                                "/api/auth/password/forgot",
                                "/api/auth/password/reset"
                        ).permitAll()

                                // PUBLIC: API documentation.
                                .requestMatchers(
                                        "/swagger-ui/**",
                                        "/v3/api-docs/**"
                                ).permitAll()

// PUBLIC: Email verification.
// Customers must be able to verify before logging in.
                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/v1/customers/verify-email"
                                ).permitAll()

                                .requestMatchers(
                                        HttpMethod.POST,
                                        "/api/v1/customers/verify-email"
                                ).permitAll()

// PROTECTED: Customer endpoints.
                                .requestMatchers(
                                        "/api/v1/customers/**",
                                        "/api/v1/customer/**",
                                        "/api/customers/**"
                                ).hasRole("CUSTOMER")

                        // PROTECTED: Administrator endpoints.
                        .requestMatchers(
                                "/api/v1/admin/**",
                                "/api/admin/**"
                        ).hasRole("ADMIN")

                        // Everything else requires authentication.
                        .anyRequest().authenticated()
                )

                // Session management.
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                )

                // Persist the security context.
                .securityContext(context -> context
                        .securityContextRepository(securityContextRepository)
                )

                // Disable default login mechanisms.
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable());

        return http.build();
    }
}
