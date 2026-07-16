package com.visitedplaces.service.impl;

import com.visitedplaces.dto.request.PlaceRequestDTO;
import com.visitedplaces.dto.response.PagedResponse;
import com.visitedplaces.dto.response.PlaceResponseDTO;
import com.visitedplaces.entity.Brand;
import com.visitedplaces.entity.Place;
import com.visitedplaces.entity.PlaceCategory;
import com.visitedplaces.entity.User;
import com.visitedplaces.exception.ResourceNotFoundException;
import com.visitedplaces.mapper.PlaceMapper;
import com.visitedplaces.repository.BrandRepository;
import com.visitedplaces.repository.PlaceRepository;
import com.visitedplaces.service.PlaceService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of PlaceService.
 *
 * Responsibilities:
 * - Full CRUD for visited places, always scoped to the authenticated user.
 * - Resolves the authenticated user from the Spring Security context.
 * - Resolves the Brand entity from brandId before persisting a Place.
 * - Applies all optional filters for the list operation.
 *
 * Dependencies: PlaceRepository, BrandRepository, PlaceMapper.
 *
 * Design decision: The authenticated user is retrieved from SecurityContextHolder
 * inside each method so the service is self-contained. Controllers do not need
 * to pass the user explicitly, which reduces coupling and prevents mistakes.
 */
@Service
public class PlaceServiceImpl implements PlaceService {

    private static final Logger log = LoggerFactory.getLogger(PlaceServiceImpl.class);

    @Autowired
    private  PlaceRepository placeRepository;
    @Autowired
    private  BrandRepository brandRepository;
    @Autowired
    private  PlaceMapper placeMapper;

    // -------------------------------------------------------------------------
    // Create
    // -------------------------------------------------------------------------

    @Override
    @Transactional
    public PlaceResponseDTO create(PlaceRequestDTO request) {
        User currentUser = getAuthenticatedUser();
        log.info("User {} creating new place: {}", currentUser.getId(), request.getName());

        Brand brand = resolveBrand(request.getBrandId());

        Place place = placeMapper.toEntity(request);
        place.setUser(currentUser);
        place.setBrand(brand);

        Place saved = placeRepository.save(place);
        log.info("Place created with ID: {}", saved.getId());

        return placeMapper.toResponseDTO(saved);
    }

    // -------------------------------------------------------------------------
    // Read
    // -------------------------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<PlaceResponseDTO> findAll(String state, PlaceCategory category, Long brandId, LocalDate visitDateFrom, LocalDate visitDateTo, String name, int page, int size) {

        User currentUser = getAuthenticatedUser();
        log.debug("User {} listing places — page: {}, size: {}", currentUser.getId(), page, size);

        Pageable pageable = PageRequest.of(page, size);

        Specification<Place> spec = (root, query, cb) -> {
            if (Long.class != query.getResultType() && long.class != query.getResultType()) {
                root.fetch("brand", JoinType.INNER);
            }

            List<Predicate> predicates = new ArrayList<>();

            predicates.add(cb.equal(root.get("user"), currentUser));

            if (state != null && !state.trim().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("state")), "%" + state.trim().toLowerCase() + "%"));
            }

            if (category != null) {
                predicates.add(cb.equal(root.get("category"), category));
            }

            if (brandId != null) {
                predicates.add(cb.equal(root.get("brand").get("id"), brandId));
            }

            if (visitDateFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("visitDate"), visitDateFrom));
            }

            if (visitDateTo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("visitDate"), visitDateTo));
            }

            if (name != null && !name.trim().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + name.trim().toLowerCase() + "%"));
            }

            query.orderBy(cb.desc(root.get("visitDate")));

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Place> placePage = placeRepository.findAll(spec, pageable);

        Page<PlaceResponseDTO> dtoPage = placePage.map(placeMapper::toResponseDTO);
        return PagedResponse.from(dtoPage);
    }
    @Override
    @Transactional(readOnly = true)
    public PagedResponse<PlaceResponseDTO> findAll(int page,int size) {
        Pageable pageable = PageRequest.of(page, size);
        User currentUser = getAuthenticatedUser();
        log.debug("User {} listing places — page: {}, size: {}",
                currentUser.getId(), pageable.getPageNumber(), pageable.getPageSize());

        // 1. Dejas que la base de datos haga la paginación real
        Page<Place> placePage = placeRepository.findAll(pageable);

        // 2. Mapeas la página de entidades a una página de DTOs usando streams
        Page<PlaceResponseDTO> dtoPage = placePage.map(place -> placeMapper.toResponseDTO(place));

        // O usando referencia de método si tu mapper lo permite: placePage.map(placeMapper::toResponseDTO);

        return PagedResponse.from(dtoPage);
    }

    @Override
    @Transactional(readOnly = true)
    public PlaceResponseDTO findById(Long id) {
        User currentUser = getAuthenticatedUser();
        log.debug("User {} fetching place ID: {}", currentUser.getId(), id);

        Place place = placeRepository.findByIdAndUser(id, currentUser)
                .orElseThrow(() -> new ResourceNotFoundException("Place", id));

        return placeMapper.toResponseDTO(place);
    }

    // -------------------------------------------------------------------------
    // Update
    // -------------------------------------------------------------------------

    @Override
    @Transactional
    public PlaceResponseDTO update(Long id, PlaceRequestDTO request) {
        User currentUser = getAuthenticatedUser();
        log.info("User {} updating place ID: {}", currentUser.getId(), id);

        Place place = placeRepository.findByIdAndUser(id, currentUser)
                .orElseThrow(() -> new ResourceNotFoundException("Place", id));

        // Update scalar fields via mapper (brand and user are excluded)
        placeMapper.updateEntityFromDTO(request, place);

        // If the brand changed, resolve and set the new brand entity
        if (!place.getBrand().getId().equals(request.getBrandId())) {
            Brand brand = resolveBrand(request.getBrandId());
            place.setBrand(brand);
        }

        Place updated = placeRepository.save(place);
        log.info("Place updated successfully: {}", updated.getId());

        return placeMapper.toResponseDTO(updated);
    }

    // -------------------------------------------------------------------------
    // Delete
    // -------------------------------------------------------------------------

    @Override
    @Transactional
    public void delete(Long id) {
        User currentUser = getAuthenticatedUser();
        log.info("User {} deleting place ID: {}", currentUser.getId(), id);

        if (!placeRepository.existsByIdAndUser(id, currentUser)) {
            throw new ResourceNotFoundException("Place", id);
        }

        placeRepository.deleteById(id);
        log.info("Place deleted: {}", id);
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    /**
     * Retrieves the currently authenticated user from the Spring Security context.
     * The User entity implements UserDetails so it can be cast directly.
     *
     * @return the authenticated User entity
     */
    private User getAuthenticatedUser() {
        return (User) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
    }

    /**
     * Resolves a Brand entity by ID.
     * Throws ResourceNotFoundException if the brand does not exist.
     *
     * @param brandId the brand ID
     * @return the Brand entity
     */
    private Brand resolveBrand(Long brandId) {
        return brandRepository.findById(brandId)
                .orElseThrow(() -> new ResourceNotFoundException("Brand", brandId));
    }
}
