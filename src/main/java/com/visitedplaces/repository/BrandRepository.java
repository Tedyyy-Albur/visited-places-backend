package com.visitedplaces.repository;

import com.visitedplaces.entity.Brand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for Brand entity.
 *
 * Responsibilities:
 * - Provides CRUD operations via JpaRepository.
 * - Exposes lookup and existence check by name for uniqueness enforcement.
 *
 * No business logic lives here — only database communication.
 */
@Repository
public interface BrandRepository extends JpaRepository<Brand, Long> {

    /**
     * Finds a brand by its exact name (case-sensitive).
     *
     * @param name the brand name
     * @return an Optional containing the brand if found
     */
    Optional<Brand> findByName(String name);

    /**
     * Checks whether a brand with the given name already exists.
     * Used during brand creation to prevent duplicates.
     *
     * @param name the brand name to check
     * @return true if a brand with this name exists
     */
    boolean existsByName(String name);

    /**
     * Checks whether a brand with the given name already exists,
     * excluding a specific brand ID. Used during brand update.
     *
     * @param name the brand name to check
     * @param id   the brand ID to exclude from the check
     * @return true if another brand with this name exists
     */
    boolean existsByNameAndIdNot(String name, Long id);
}
