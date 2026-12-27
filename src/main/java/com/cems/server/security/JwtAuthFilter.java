package com.cems.server.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

public class JwtAuthFilter extends OncePerRequestFilter {

    public static final String AUTH_ERROR_ATTR = "authError";

    private static final Logger log = LoggerFactory.getLogger(JwtAuthFilter.class);

    private final JwtVerifier jwtVerifier;
    private final AuthenticatedUserLoader userLoader;

    public JwtAuthFilter(JwtVerifier jwtVerifier, AuthenticatedUserLoader userLoader) {
        this.jwtVerifier = jwtVerifier;
        this.userLoader = userLoader;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain chain) throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header == null || !header.startsWith("Bearer ")) {
            chain.doFilter(request, response);
            return;
        }

        try {
            Claims claims = jwtVerifier.extractClaims(header.substring(7));
            AuthenticatedUser principal = userLoader.load(UUID.fromString(claims.getSubject()));

            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
        } catch (JwtException e) {
            log.debug("Rejected JWT: {}", e.getMessage());
        } catch (AuthenticationException e) {
            // Stay anonymous; the entry point reads this and writes the response
            log.debug("Rejected user: {}", e.getMessage());
            request.setAttribute(AUTH_ERROR_ATTR, e);
        }

        chain.doFilter(request, response);
    }
}