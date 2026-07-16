package com.visitedplaces.dto.response;

import lombok.*;

/**
 * Response DTO for successful authentication (register or login).
 *
 * Responsibilities:
 * - Returns the JWT token and basic user info to the client.
 * - Never exposes sensitive data such as the password hash.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponseDTO {

    private String token;
    private String tokenType;
    private Long userId;
    private String name;
    private String email;

    public static AuthResponseDTO of(String token, Long userId, String name, String email) {
        return AuthResponseDTO.builder()
                .token(token)
                .tokenType("Bearer")
                .userId(userId)
                .name(name)
                .email(email)
                .build();
    }
}
