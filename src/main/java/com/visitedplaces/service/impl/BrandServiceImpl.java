package com.visitedplaces.service.impl;

import com.visitedplaces.dto.request.BrandRequestDTO;
import com.visitedplaces.dto.response.BrandResponseDTO;
import com.visitedplaces.entity.Brand;
import com.visitedplaces.exception.DuplicateResourceException;
import com.visitedplaces.exception.ResourceNotFoundException;
import com.visitedplaces.mapper.BrandMapper;
import com.visitedplaces.repository.BrandRepository;
import com.visitedplaces.service.BrandService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of BrandService.
 *
 * Responsibilities:
 * - Full CRUD for brands with uniqueness validation on name.
 * - Brands are global entities — not scoped to any specific user.
 * - Uses BrandMapper for entity <-> DTO conversion.
 *
 * Dependencies: BrandRepository, BrandMapper.
 */
@Service
@RequiredArgsConstructor
public class BrandServiceImpl implements BrandService {

    private static final Logger log = LoggerFactory.getLogger(BrandServiceImpl.class);

    private final BrandRepository brandRepository;
    private final BrandMapper brandMapper;

    @Override
    @Transactional
    public BrandResponseDTO create(BrandRequestDTO request) {
        log.info("Creating brand with name: {}", request.getName());

        if (brandRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException(
                    "Brand with name '" + request.getName() + "' already exists");
        }

        Brand brand = brandMapper.toEntity(request);
        Brand saved = brandRepository.save(brand);

        log.info("Brand created with ID: {}", saved.getId());
        return brandMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BrandResponseDTO> findAll() {
        log.debug("Fetching all brands");
        return brandRepository.findAll()
                .stream()
                .map(brandMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BrandResponseDTO findById(Long id) {
        log.debug("Fetching brand with ID: {}", id);
        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Brand", id));
        return brandMapper.toResponseDTO(brand);
    }

    @Override
    @Transactional
    public BrandResponseDTO update(Long id, BrandRequestDTO request) {
        log.info("Updating brand with ID: {}", id);

        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Brand", id));

        // Check uniqueness excluding the current brand being updated
        if (brandRepository.existsByNameAndIdNot(request.getName(), id)) {
            throw new DuplicateResourceException(
                    "Brand with name '" + request.getName() + "' already exists");
        }

        brandMapper.updateEntityFromDTO(request, brand);
        Brand updated = brandRepository.save(brand);

        log.info("Brand updated successfully: {}", updated.getId());
        return brandMapper.toResponseDTO(updated);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.info("Deleting brand with ID: {}", id);

        if (!brandRepository.existsById(id)) {
            throw new ResourceNotFoundException("Brand", id);
        }

        brandRepository.deleteById(id);
        log.info("Brand deleted: {}", id);
    }
}
