package com.visitedplaces.service;

import com.visitedplaces.dto.request.BrandRequestDTO;
import com.visitedplaces.dto.response.BrandResponseDTO;

import java.util.List;

/**
 * Contract for brand management operations.
 *
 * Responsibilities:
 * - CRUD operations for brands.
 * - Brands are global (not user-scoped) and reusable across all users.
 */
public interface BrandService {

    /**
     * Creates a new brand.
     *
     * @param request the brand data
     * @return the created brand
     */
    BrandResponseDTO create(BrandRequestDTO request);

    /**
     * Returns all brands ordered by name.
     *
     * @return list of all brands
     */
    List<BrandResponseDTO> findAll();

    /**
     * Returns a single brand by ID.
     *
     * @param id the brand ID
     * @return the brand data
     */
    BrandResponseDTO findById(Long id);

    /**
     * Updates an existing brand.
     *
     * @param id      the brand ID to update
     * @param request the updated brand data
     * @return the updated brand
     */
    BrandResponseDTO update(Long id, BrandRequestDTO request);

    /**
     * Deletes a brand by ID.
     *
     * @param id the brand ID to delete
     */
    void delete(Long id);
}
