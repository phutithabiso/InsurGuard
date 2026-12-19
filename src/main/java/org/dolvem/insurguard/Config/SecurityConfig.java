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
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

@Configuration
public class SecurityConfig {

    //using Argon password encoder to generate the salted password hash
    @Bean
    public PasswordEncoder passwordEncoder() {

        return  Argon2PasswordEncoder
                .defaultsForSpringSecurity_v5_8();

    }
    // retrieve customer credentials and verified submitted password
    @Bean
    public DaoAuthenticationProvider daoAuthenticationProvider(
            UserDetailsServiceImpl userDetailsService,
            PasswordEncoder passwordEncoder
    ) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }
    // am confiquring authentication infrastructure to provide the manager
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration
    ) throws Exception {

        return configuration.getAuthenticationManager();
    }
    // To persist authentication in the HTTP session
    @Bean
    public SecurityContextRepository securityContextRepository() {

        return new HttpSessionSecurityContextRepository();
    }
    // SecurityFilterChain to determine  which HTTP request are public
    //and how to handle sessions and unauthorized access
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            SecurityContextRepository securityContextRepository
    ) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // public customer register endpoint
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/customers/register"
                        )
                        .permitAll()
                        // public authentication endpoint
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/auth/login",
                                "/api/v1/auth/mfa/select",
                                "/api/v1/auth/mfa/verify",
                                "/api/auth/password/forgot",
                                "/api/auth/password/reset"


                ).permitAll()
                        // for public documentation
                                .requestMatchers(
                        "/swagger-ui/**",
                                        "/v3/api/docs/**")
                        .permitAll()
                        // customer endpoint
                        .requestMatchers("/api/customers/**")
                         .hasRole("CUSTOMER")

                        //Admin endpoint
                        .requestMatchers("/api/admin/**")
                         .hasRole("ADMIN")

                // everything else requires authentication
                .anyRequest().authenticated())

                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.IF_REQUIRED
                        ))
                .securityContext(context -> context
                        .securityContextRepository(securityContextRepository))
                .formLogin(form -> form.disable())
                .httpBasic(bacicket -> bacicket.disable());

    return http.build();
    }
}
