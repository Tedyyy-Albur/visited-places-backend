package com.visitedplaces.repository;

import com.visitedplaces.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for User entity.
 *
 * Responsibilities:
 * - Provides CRUD operations via JpaRepository.
 * - Exposes lookup by email, used by Spring Security's UserDetailsService.
 *
 * No business logic lives here — only database communication.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Finds a user by their email address.
     * Used during authentication to load user credentials.
     *
     * @param email the user's email address
     * @return an Optional containing the user if found
     */
    Optional<User> findByEmail(String email);

    /**
     * Checks whether a user with the given email already exists.
     * Used during registration to prevent duplicate accounts.
     *
     * @param email the email to check
     * @return true if a user with this email exists
     */
    boolean existsByEmail(String email);
}
