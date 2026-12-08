package com.foodgravity.customer.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.foodgravity.customer.security.InternalApiKeyFilter;
import com.foodgravity.customer.security.JwtAuthenticationFilter;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    private final InternalApiKeyFilter internalApiKeyFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .cors(cors -> cors.configure(http))

            .sessionManagement(session -> session
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authorizeHttpRequests(auth -> auth

                    // Public authentication APIs
                    .requestMatchers(
                            "/api/v1/auth/register",
                            "/api/v1/auth/verify-email",
                            "/api/v1/auth/login",
                            "/api/v1/auth/forgot-password",
                            "/api/v1/auth/reset-password",
                            "/api/v1/auth/resend-otp",
                            "/api/v1/auth/google"
                    ).permitAll()

                    // Internal Admin APIs
                    .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")

                    // All other APIs require authentication
                    .anyRequest().authenticated()
            )

            // JWT authentication
            .addFilterBefore(
                    jwtAuthenticationFilter,
                    UsernamePasswordAuthenticationFilter.class
            )

            // Internal API key authentication
            .addFilterAfter(
                    internalApiKeyFilter,
                    JwtAuthenticationFilter.class
            );

        return http.build();
    }
}