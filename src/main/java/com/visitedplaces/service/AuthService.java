package com.visitedplaces.service;

import com.visitedplaces.dto.request.LoginRequestDTO;
import com.visitedplaces.dto.request.RegisterRequestDTO;
import com.visitedplaces.dto.response.AuthResponseDTO;

/**
 * Contract for authentication operations.
 *
 * Responsibilities:
 * - User registration with password encryption.
 * - User login with JWT generation.
 */
public interface AuthService {

    /**
     * Registers a new user account.
     *
     * @param request the registration data
     * @return an AuthResponseDTO containing the JWT and user info
     */
    AuthResponseDTO register(RegisterRequestDTO request);

    /**
     * Authenticates an existing user and returns a JWT.
     *
     * @param request the login credentials
     * @return an AuthResponseDTO containing the JWT and user info
     */
    AuthResponseDTO login(LoginRequestDTO request);
}
