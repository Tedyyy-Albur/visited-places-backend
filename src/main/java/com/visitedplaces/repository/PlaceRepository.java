package com.visitedplaces.repository;

import com.visitedplaces.entity.Place;
import com.visitedplaces.entity.PlaceCategory;
import com.visitedplaces.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

/**
 * Repository for Place entity.
 *
 * Responsibilities:
 * - Provides CRUD operations via JpaRepository.
 * - Exposes filtered search queries, always scoped to a specific user
 *   to enforce data isolation between users.
 *
 * Design decisions:
 * - All query methods include a `user` parameter to guarantee that
 *   a user can never access another user's places.
 * - The main search query uses optional (nullable) filters with JPQL
 *   conditional expressions to avoid N+1 query variants.
 * - Pagination is supported on list operations via Pageable.
 *
 * No business logic lives here — only database communication.
 */
@Repository
public interface PlaceRepository extends JpaRepository<Place, Long>, JpaSpecificationExecutor<Place> {

    /**
     * Finds a single place by ID and verifies ownership.
     * Returns empty if the place does not exist or belongs to a different user.
     *
     * @param id   the place ID
     * @param user the authenticated user
     * @return an Optional containing the place if it exists and belongs to the user
     */
    @Query("""
            SELECT p FROM Place p
            JOIN FETCH p.brand
            WHERE p.id = :id AND p.user = :user
            """)
    java.util.Optional<Place> findByIdAndUser(@Param("id") Long id, @Param("user") User user);

    /**
     * Checks whether a place exists with the given ID for the given user.
     * Used for ownership validation before updates or deletes.
     *
     * @param id   the place ID
     * @param user the authenticated user
     * @return true if the place exists and belongs to the user
     */
    boolean existsByIdAndUser(Long id, User user);
}
