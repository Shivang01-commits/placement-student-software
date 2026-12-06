package com.academic.erp.placement.security;

import com.academic.erp.placement.dto.AuthTokenResponse;
import com.academic.erp.placement.service.AuthTokenService;
import com.academic.erp.placement.service.UserRoleService;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.beans.factory.annotation.Value;
import jakarta.servlet.http.Cookie;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.util.Locale;

@Component
public class OAuth2LoginSuccessHandler
        implements AuthenticationSuccessHandler {

    private final AuthTokenService authTokenService;
    private final UserRoleService userRoleService;
    private final ObjectMapper objectMapper;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    public OAuth2LoginSuccessHandler(
            AuthTokenService authTokenService,
            UserRoleService userRoleService,
            ObjectMapper objectMapper) {

        this.authTokenService = authTokenService;
        this.userRoleService = userRoleService;
        this.objectMapper = objectMapper;
    }

    // Called by Spring Security after successful Google authentication.
    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication)
            throws IOException, ServletException {

        // Google OIDC login should provide an OidcUser principal.
        if (!(authentication.getPrincipal() instanceof OidcUser oidcUser)) {
            response.sendError(
                    HttpStatus.UNAUTHORIZED.value(),
                    "Invalid Google authentication"
            );
            return;
        }

        // Accept only email addresses verified by Google.
        Boolean emailVerified = oidcUser.getClaim("email_verified");

        if (!Boolean.TRUE.equals(emailVerified)) {
            response.sendError(
                    HttpStatus.UNAUTHORIZED.value(),
                    "Google email address is not verified"
            );
            return;
        }

        String email = oidcUser.getEmail();

        if (email == null || email.isBlank()) {
            response.sendError(
                    HttpStatus.UNAUTHORIZED.value(),
                    "Google account does not provide an email"
            );
            return;
        }

        email = email.trim().toLowerCase(Locale.ROOT);

        try {
            // Determine the role using our own database.
            String role = userRoleService.getRoleByEmail(email);

            // Generate the access and refresh token pair.
            AuthTokenResponse tokens =
                    authTokenService.createTokenPair(email, role);

           // Store the access token in an HttpOnly cookie.
            Cookie accessCookie = new Cookie(
                    "accessToken",
                    tokens.accessToken()
            );
            accessCookie.setHttpOnly(true);
            accessCookie.setSecure(false); // Local development uses HTTP.
            accessCookie.setPath("/");
            accessCookie.setAttribute("SameSite", "Lax");
            accessCookie.setMaxAge(15 * 60);
            response.addCookie(accessCookie);

           // Store the refresh token in an HttpOnly cookie.
            Cookie refreshCookie = new Cookie(
                    "refreshToken",
                    tokens.refreshToken()
            );
            refreshCookie.setHttpOnly(true);
            refreshCookie.setSecure(false); // Enable HTTPS in production.
            refreshCookie.setPath("/");
            refreshCookie.setAttribute("SameSite", "Lax");
            refreshCookie.setMaxAge(7 * 24 * 60 * 60);
            response.addCookie(refreshCookie);

            // Google session was only needed for OAuth authentication.
             // The JWT cookies will handle subsequent API authentication.
            SecurityContextHolder.clearContext();

            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            Cookie jsessionCookie = new Cookie("JSESSIONID", null);
            jsessionCookie.setPath("/");
            jsessionCookie.setMaxAge(0);  // ← tells browser: "delete this now"
            response.addCookie(jsessionCookie);


            // Redirect the browser to the React frontend.
            response.sendRedirect(frontendUrl + "/dashboard");

        } catch (ResponseStatusException exception) {

            response.sendError(
                    exception.getStatusCode().value(),
                    exception.getReason()
            );
        }
    }
}
