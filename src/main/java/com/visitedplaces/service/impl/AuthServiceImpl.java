package com.visitedplaces.service.impl;

import com.visitedplaces.dto.request.LoginRequestDTO;
import com.visitedplaces.dto.request.RegisterRequestDTO;
import com.visitedplaces.dto.response.AuthResponseDTO;
import com.visitedplaces.entity.User;
import com.visitedplaces.exception.DuplicateResourceException;
import com.visitedplaces.exception.InvalidCredentialsException;
import com.visitedplaces.repository.UserRepository;
import com.visitedplaces.service.AuthService;
import com.visitedplaces.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of AuthService.
 *
 * Responsibilities:
 * - Validates that no duplicate email exists before registering.
 * - Encodes password with BCrypt before persisting.
 * - Verifies credentials during login without revealing which field is wrong.
 * - Generates JWT tokens via JwtUtils.
 *
 * Dependencies: UserRepository, PasswordEncoder, JwtUtils.
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @Override
    @Transactional
    public AuthResponseDTO register(RegisterRequestDTO request) {
        log.info("Registering new user with email: {}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                    "Email '" + request.getEmail() + "' is already registered");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .build();

        User savedUser = userRepository.save(user);
        String token = jwtUtils.generateToken(savedUser);

        log.info("User registered successfully with ID: {}", savedUser.getId());

        return AuthResponseDTO.of(token, savedUser.getId(), savedUser.getName(), savedUser.getEmail());
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponseDTO login(LoginRequestDTO request) {
        log.info("Login attempt for email: {}", request.getEmail());

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            // Same exception as "user not found" — avoids email enumeration
            throw new InvalidCredentialsException();
        }

        String token = jwtUtils.generateToken(user);

        log.info("User logged in successfully: {}", user.getId());

        return AuthResponseDTO.of(token, user.getId(), user.getName(), user.getEmail());
    }
}
