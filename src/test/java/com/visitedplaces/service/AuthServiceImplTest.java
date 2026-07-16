package com.visitedplaces.service;

import com.visitedplaces.dto.request.LoginRequestDTO;
import com.visitedplaces.dto.request.RegisterRequestDTO;
import com.visitedplaces.dto.response.AuthResponseDTO;
import com.visitedplaces.entity.User;
import com.visitedplaces.exception.DuplicateResourceException;
import com.visitedplaces.exception.InvalidCredentialsException;
import com.visitedplaces.repository.UserRepository;
import com.visitedplaces.service.impl.AuthServiceImpl;
import com.visitedplaces.utils.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

/**
 * Unit tests for AuthServiceImpl.
 *
 * Covers:
 * - register: success, duplicate email
 * - login: success, user not found, wrong password
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AuthServiceImpl Tests")
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtils jwtUtils;

    @InjectMocks
    private AuthServiceImpl authService;

    private RegisterRequestDTO registerRequest;
    private LoginRequestDTO loginRequest;
    private User savedUser;

    @BeforeEach
    void setUp() {
        registerRequest = RegisterRequestDTO.builder()
                .name("Juan Perez")
                .email("juan@example.com")
                .password("password123")
                .build();

        loginRequest = LoginRequestDTO.builder()
                .email("juan@example.com")
                .password("password123")
                .build();

        savedUser = User.builder()
                .id(1L)
                .name("Juan Perez")
                .email("juan@example.com")
                .password("$2a$12$encodedPassword")
                .build();
    }

    // =========================================================================
    // register()
    // =========================================================================

    @Nested
    @DisplayName("register()")
    class RegisterTests {

        @Test
        @DisplayName("Should register a new user and return JWT token")
        void shouldRegisterNewUserSuccessfully() {
            // Given
            given(userRepository.existsByEmail(registerRequest.getEmail())).willReturn(false);
            given(passwordEncoder.encode(registerRequest.getPassword())).willReturn("$2a$12$encodedPassword");
            given(userRepository.save(any(User.class))).willReturn(savedUser);
            given(jwtUtils.generateToken(any(User.class))).willReturn("mocked.jwt.token");

            // When
            AuthResponseDTO result = authService.register(registerRequest);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getToken()).isEqualTo("mocked.jwt.token");
            assertThat(result.getTokenType()).isEqualTo("Bearer");
            assertThat(result.getEmail()).isEqualTo("juan@example.com");
            assertThat(result.getName()).isEqualTo("Juan Perez");
            assertThat(result.getUserId()).isEqualTo(1L);

            then(userRepository).should().save(any(User.class));
            then(passwordEncoder).should().encode(registerRequest.getPassword());
        }

        @Test
        @DisplayName("Should throw DuplicateResourceException when email already exists")
        void shouldThrowDuplicateExceptionWhenEmailExists() {
            // Given
            given(userRepository.existsByEmail(registerRequest.getEmail())).willReturn(true);

            // When / Then
            assertThatThrownBy(() -> authService.register(registerRequest))
                    .isInstanceOf(DuplicateResourceException.class)
                    .hasMessageContaining("juan@example.com");

            then(userRepository).should(never()).save(any(User.class));
        }
    }

    // =========================================================================
    // login()
    // =========================================================================

    @Nested
    @DisplayName("login()")
    class LoginTests {

        @Test
        @DisplayName("Should login successfully and return JWT token")
        void shouldLoginSuccessfully() {
            // Given
            given(userRepository.findByEmail(loginRequest.getEmail())).willReturn(Optional.of(savedUser));
            given(passwordEncoder.matches(loginRequest.getPassword(), savedUser.getPassword())).willReturn(true);
            given(jwtUtils.generateToken(savedUser)).willReturn("mocked.jwt.token");

            // When
            AuthResponseDTO result = authService.login(loginRequest);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getToken()).isEqualTo("mocked.jwt.token");
            assertThat(result.getEmail()).isEqualTo("juan@example.com");
        }

        @Test
        @DisplayName("Should throw InvalidCredentialsException when user not found")
        void shouldThrowInvalidCredentialsWhenUserNotFound() {
            // Given
            given(userRepository.findByEmail(loginRequest.getEmail())).willReturn(Optional.empty());

            // When / Then
            assertThatThrownBy(() -> authService.login(loginRequest))
                    .isInstanceOf(InvalidCredentialsException.class)
                    .hasMessageContaining("Invalid email or password");

            then(jwtUtils).should(never()).generateToken(any());
        }

        @Test
        @DisplayName("Should throw InvalidCredentialsException when password is wrong")
        void shouldThrowInvalidCredentialsWhenPasswordWrong() {
            // Given
            given(userRepository.findByEmail(loginRequest.getEmail())).willReturn(Optional.of(savedUser));
            given(passwordEncoder.matches(loginRequest.getPassword(), savedUser.getPassword())).willReturn(false);

            // When / Then
            assertThatThrownBy(() -> authService.login(loginRequest))
                    .isInstanceOf(InvalidCredentialsException.class)
                    .hasMessageContaining("Invalid email or password");

            then(jwtUtils).should(never()).generateToken(any());
        }
    }
}
