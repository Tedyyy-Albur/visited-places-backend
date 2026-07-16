package com.visitedplaces.security;

import com.visitedplaces.utils.JwtUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT Authentication Filter — runs once per request.
 *
 * Responsibilities:
 * - Extracts the JWT token from the Authorization header.
 * - Validates the token using JwtUtils.
 * - Loads the user from the database via UserDetailsService.
 * - Populates the Spring SecurityContext if the token is valid.
 *
 * Design decisions:
 * - Extends OncePerRequestFilter to guarantee single execution per request.
 * - If the token is missing or invalid, the filter passes the request through
 *   without setting authentication — Spring Security will then reject protected
 *   endpoints with 401 automatically.
 * - Does NOT short-circuit on missing tokens so public endpoints (/auth/**)
 *   are not blocked.
 *
 * Dependencies: JwtUtils, UserDetailsServiceImpl.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtUtils jwtUtils;
    private final UserDetailsServiceImpl userDetailsService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        final String token = extractTokenFromRequest(request);

        // No token present — continue chain without authentication
        if (token == null) {
            filterChain.doFilter(request, response);
            return;
        }

        // Token present but invalid (expired, malformed, etc.) — continue without auth
        if (!jwtUtils.validateToken(token)) {
            log.debug("JWT token validation failed for request: {}", request.getRequestURI());
            filterChain.doFilter(request, response);
            return;
        }

        // Token is valid — only set authentication if not already set (avoid redundant work)
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            String email = jwtUtils.extractUsername(token);
            UserDetails userDetails = userDetailsService.loadUserByUsername(email);

            if (jwtUtils.isTokenValid(token, userDetails)) {
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authToken);
                log.debug("Authentication set for user: {} on path: {}",
                        email, request.getRequestURI());
            }
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Extracts the JWT token from the Authorization header.
     * Expects the format: "Bearer <token>"
     *
     * @param request the incoming HTTP request
     * @return the raw token string, or null if not present or malformed
     */
    private String extractTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader(AUTHORIZATION_HEADER);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(BEARER_PREFIX)) {
            return bearerToken.substring(BEARER_PREFIX.length());
        }
        return null;
    }
}
