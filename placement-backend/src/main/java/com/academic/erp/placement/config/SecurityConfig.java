package com.academic.erp.placement.config;

import com.academic.erp.placement.security.JwtAuthenticationFilter;
import com.academic.erp.placement.security.OAuth2LoginSuccessHandler;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;

import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final OAuth2LoginSuccessHandler oauth2LoginSuccessHandler;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            OAuth2LoginSuccessHandler oauth2LoginSuccessHandler) {

        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.oauth2LoginSuccessHandler = oauth2LoginSuccessHandler;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                // Our APIs use JWT authentication instead of CSRF tokens.
                .csrf(AbstractHttpConfigurer::disable)

                .authorizeHttpRequests(auth -> auth

                        // Swagger documentation remains publicly accessible.
                        .requestMatchers(
                                "/error",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // Google OAuth login and callback endpoints.
                        .requestMatchers(
                                "/oauth2/**",
                                "/login/**"
                        ).permitAll()

                        // Refresh and logout use refresh tokens.
                        .requestMatchers(
                                "/api/auth/refresh",
                                "/api/auth/logout"
                        ).permitAll()

                        // Only employees with the admin role can manage placements.
                        .requestMatchers("/api/admin/**")
                        .hasRole("ADMIN")

                        // Student-specific APIs.
                        .requestMatchers("/api/students/**")
                        .hasRole("STUDENT")

                        .requestMatchers("/api/applications/**")
                        .hasRole("STUDENT")

                        // Everything else requires authentication.
                        .anyRequest().authenticated()
                )

                // Enable Google OpenID Connect login.
                .oauth2Login(oauth2 -> oauth2
                        .successHandler(oauth2LoginSuccessHandler)
                )

                // OAuth requires a session during its login handshake.
                // API authentication itself uses JWTs.
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                )

                // Return HTTP errors instead of redirecting API clients to a login page.
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint((request, response, exception) ->
                                response.sendError(401, "Authentication required")
                        )
                        .accessDeniedHandler((request, response, exception) ->
                                response.sendError(403, "Access denied")
                        )
                )

                // Add our JWT filter before Spring's username/password filter.
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                )

                // Disable unused authentication mechanisms.
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable);

        return http.build();
    }
}
