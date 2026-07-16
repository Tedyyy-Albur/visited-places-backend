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
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Handles access denied responses for authenticated users without sufficient permissions.
 *
 * Responsibilities:
 * - Returns a consistent JSON 403 response when an authenticated user
 *   tries to access a resource they are not authorized for.
 *
 * Design decision: Complements JwtAuthenticationEntryPoint — that handles 401
 * (not authenticated), this handles 403 (authenticated but not authorized).
 *
 * Dependencies: ObjectMapper (for JSON serialization).
 */
@Component
@RequiredArgsConstructor
public class JwtAccessDeniedHandler implements AccessDeniedHandler {

    private static final Logger log = LoggerFactory.getLogger(JwtAccessDeniedHandler.class);

    private final ObjectMapper objectMapper;

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException) throws IOException {

        log.warn("Access denied to [{}]: {}", request.getRequestURI(), accessDeniedException.getMessage());

        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        ApiResponse<Void> body = ApiResponse.error("Access denied. You do not have permission to perform this action.");
        objectMapper.writeValue(response.getOutputStream(), body);
    }
}
