package com.visitedplaces.mapper;

import com.visitedplaces.dto.request.BrandRequestDTO;
import com.visitedplaces.dto.response.BrandResponseDTO;
import com.visitedplaces.entity.Brand;
import org.mapstruct.*;

/**
 * MapStruct mapper for Brand entity.
 *
 * Responsibilities:
 * - Converts Brand entity to BrandResponseDTO.
 * - Converts BrandRequestDTO to Brand entity for creation.
 * - Applies partial updates from BrandRequestDTO to an existing Brand entity.
 *
 * Design decision: componentModel = "spring" makes MapStruct generate a
 * Spring @Component so it can be injected via @Autowired or constructor injection.
 *
 * totalPlaces is mapped from the size of the places collection.
 * id and createdAt are ignored during creation (set by JPA/Auditing).
 */
@Mapper(componentModel = "spring")
public interface BrandMapper {

    /**
     * Maps a Brand entity to a BrandResponseDTO.
     * Derives totalPlaces from the size of the places list.
     */
    @Mapping(target = "totalPlaces", expression = "java(brand.getPlaces().size())")
    BrandResponseDTO toResponseDTO(Brand brand);

    /**
     * Maps a BrandRequestDTO to a new Brand entity.
     * id, createdAt, and places are excluded (managed by JPA).
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "places", ignore = true)
    Brand toEntity(BrandRequestDTO dto);

    /**
     * Applies changes from a BrandRequestDTO to an existing Brand entity.
     * Null values in the DTO are ignored to support partial updates.
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "places", ignore = true)
    void updateEntityFromDTO(BrandRequestDTO dto, @MappingTarget Brand brand);
}
