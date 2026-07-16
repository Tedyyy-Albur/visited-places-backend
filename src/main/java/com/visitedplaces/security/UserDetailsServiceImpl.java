package com.visitedplaces.security;

import com.visitedplaces.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Spring Security UserDetailsService implementation.
 *
 * Responsibilities:
 * - Loads a User entity from the database by email (used as username).
 * - Called by Spring Security during the JWT filter chain to populate
 *   the SecurityContext after token validation.
 *
 * Design decision: The User entity implements UserDetails directly,
 * so no adapter or wrapper is needed — we return the entity as-is.
 *
 * Dependencies: UserRepository.
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private static final Logger log = LoggerFactory.getLogger(UserDetailsServiceImpl.class);

    private final UserRepository userRepository;

    /**
     * Loads a user by their email address.
     *
     * @param email the user's email (Spring Security calls this with "username")
     * @return the User entity (which implements UserDetails)
     * @throws UsernameNotFoundException if no user with the given email exists
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        log.debug("Loading user by email: {}", email);
        return userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.warn("User not found with email: {}", email);
                    return new UsernameNotFoundException("User not found with email: " + email);
                });
    }
}
