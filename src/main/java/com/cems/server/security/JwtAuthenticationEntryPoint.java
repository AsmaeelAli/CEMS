package com.cems.server.security;

import com.cems.server.exception.AccountBlockedException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

import java.io.IOException;

public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final SecurityErrorWriter writer;

    public JwtAuthenticationEntryPoint(SecurityErrorWriter writer) {
        this.writer = writer;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException ex) throws IOException {
        Object error = request.getAttribute(JwtAuthFilter.AUTH_ERROR_ATTR);

        if (error instanceof AccountBlockedException blocked) {
            writer.write(request, response, HttpStatus.UNAUTHORIZED,
                    blocked.getCode(), blocked.getMessage());
            return;
        }

        writer.write(request, response, HttpStatus.UNAUTHORIZED,
                "UNAUTHORIZED", "Authentication is required or the token is invalid");
    }
}
