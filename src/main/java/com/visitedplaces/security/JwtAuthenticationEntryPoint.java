package com.visitedplaces.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.visitedplaces.dto.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Handles unauthenticated requests to protected endpoints.
 *
 * Responsibilities:
 * - Returns a consistent JSON 401 response (using ApiResponse format)
 *   when an unauthenticated request reaches a secured endpoint.
 *
 * Design decision: Without this, Spring Security would return an HTML error page
 * or a plain text 401, breaking the consistent JSON contract of the API.
 *
 * Dependencies: ObjectMapper (for JSON serialization).
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationEntryPoint.class);

    private final ObjectMapper objectMapper;

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException) throws IOException {

        log.warn("Unauthorized request to [{}]: {}", request.getRequestURI(), authException.getMessage());

        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        ApiResponse<Void> body = ApiResponse.error("Authentication required. Please provide a valid token.");
        objectMapper.writeValue(response.getOutputStream(), body);
    }
}
