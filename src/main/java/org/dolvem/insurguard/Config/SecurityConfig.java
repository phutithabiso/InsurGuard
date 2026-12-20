
package org.dolvem.insurguard.Config;

import jakarta.servlet.DispatcherType;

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

    /*
     * 1. PASSWORD ENCODING
     *
     * Argon2 is used to securely hash customer passwords.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();
    }

    /*
     * 2. AUTHENTICATION PROVIDER
     *
     * Loads user details and verifies submitted passwords.
     */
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

    /*
     * 3. AUTHENTICATION MANAGER
     *
     * Used by the application's authentication service.
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration
    ) throws Exception {

        return configuration.getAuthenticationManager();
    }

    /*
     * 4. SECURITY CONTEXT REPOSITORY
     *
     * Persists authenticated users in HTTP sessions.
     */
    @Bean
    public SecurityContextRepository securityContextRepository() {

        return new HttpSessionSecurityContextRepository();
    }

    /*
     * 5. MAIN SECURITY FILTER CHAIN
     */
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            SecurityContextRepository securityContextRepository
    ) throws Exception {

        http

                /*
                 * CSRF
                 *
                 * Preserves the current API configuration.
                 * This must be revisited before production because
                 * the application uses session-based authentication.
                 */
                .csrf(csrf -> csrf.disable())

                /*
                 * REQUEST AUTHORIZATION
                 */
                .authorizeHttpRequests(auth -> auth

                        /*
                         * ALLOW ERROR DISPATCHES
                         *
                         * Prevents an original application exception
                         * from being hidden by a secondary 403.
                         */
                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR
                        ).permitAll()

                        /*
                         * PUBLIC: CUSTOMER REGISTRATION
                         *
                         * Customers do not need an account or login
                         * session to register.
                         */
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/customers/register"
                        ).permitAll()

                        /*
                         * PUBLIC: EMAIL VERIFICATION
                         *
                         * Customers must verify their email before
                         * they can proceed with authentication.
                         */
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/customers/verify-email"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/customers/verify-email"
                        ).permitAll()

                        /*
                         * PUBLIC: CUSTOMER AUTHENTICATION
                         */
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/auth/login",
                                "/api/v1/auth/mfa/select",
                                "/api/v1/auth/mfa/verify"
                        ).permitAll()

                        /*
                         * PUBLIC: PASSWORD RECOVERY
                         */
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/password/forgot",
                                "/api/auth/password/reset"
                        ).permitAll()

                        /*
                         * PUBLIC: API DOCUMENTATION
                         */
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()

                        /*
                         * PROTECTED: CUSTOMER RESOURCES
                         *
                         * Requires ROLE_CUSTOMER.
                         */
                        .requestMatchers(
                                "/api/v1/customers/**",
                                "/api/v1/customer/**",
                                "/api/customers/**"
                        ).hasRole("CUSTOMER")

                        /*
                         * PROTECTED: ADMINISTRATOR RESOURCES
                         *
                         * Requires ROLE_ADMIN.
                         */
                        .requestMatchers(
                                "/api/v1/admin/**",
                                "/api/admin/**"
                        ).hasRole("ADMIN")

                        /*
                         * DEFAULT SECURITY RULE
                         *
                         * Everything else requires authentication.
                         */
                        .anyRequest().authenticated()
                )

                /*
                 * 6. SESSION MANAGEMENT
                 */
                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.IF_REQUIRED
                        )
                )

                /*
                 * 7. SECURITY CONTEXT PERSISTENCE
                 */
                .securityContext(context -> context
                        .securityContextRepository(
                                securityContextRepository
                        )
                )

                /*
                 * 8. DISABLE DEFAULT AUTHENTICATION MECHANISMS
                 *
                 * The application uses its own authentication
                 * controllers and services.
                 */
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable());

        return http.build();
    }
}
