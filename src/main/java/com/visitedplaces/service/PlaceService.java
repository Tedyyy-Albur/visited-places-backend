package com.visitedplaces.service;

import com.visitedplaces.dto.request.PlaceRequestDTO;
import com.visitedplaces.dto.response.PagedResponse;
import com.visitedplaces.dto.response.PlaceResponseDTO;
import com.visitedplaces.entity.PlaceCategory;

import java.time.LocalDate;

/**
 * Contract for visited place management operations.
 *
 * Responsibilities:
 * - CRUD operations for places, always scoped to the authenticated user.
 * - Filtered and paginated listing.
 *
 * Design decision: The authenticated user is resolved inside the implementation
 * via the SecurityContext — not passed as a parameter — to keep the API clean
 * and avoid accidentally passing the wrong user from a controller.
 */
public interface PlaceService {

    /**
     * Registers a new visited place for the authenticated user.
     *
     * @param request the place data
     * @return the created place
     */
    PlaceResponseDTO create(PlaceRequestDTO request);

    /**
     * Returns a paginated and filtered list of places for the authenticated user.
     *
     * @param state         optional filter by state/city (partial match)
     * @param category      optional filter by category
     * @param brandId       optional filter by brand ID
     * @param visitDateFrom optional filter — visits from this date (inclusive)
     * @param visitDateTo   optional filter — visits up to this date (inclusive)
     * @param name          optional filter by place name (partial match)
     * @param page          zero-based page number
     * @param size          number of items per page
     * @return paginated response with places and metadata
     */
    PagedResponse<PlaceResponseDTO> findAll(
            String state,
            PlaceCategory category,
            Long brandId,
            LocalDate visitDateFrom,
            LocalDate visitDateTo,
            String name,
            int page,
            int size
    );
    PagedResponse<PlaceResponseDTO> findAll(int page,int size);

    /**
     * Returns a single place by ID, validating ownership.
     *
     * @param id the place ID
     * @return the place data
     */
    PlaceResponseDTO findById(Long id);

    /**
     * Updates an existing place, validating ownership.
     *
     * @param id      the place ID to update
     * @param request the updated place data
     * @return the updated place
     */
    PlaceResponseDTO update(Long id, PlaceRequestDTO request);

    /**
     * Deletes a place by ID, validating ownership.
     *
     * @param id the place ID to delete
     */
    void delete(Long id);
}
