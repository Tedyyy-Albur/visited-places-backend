package com.visitedplaces.mapper;

import com.visitedplaces.dto.request.PlaceRequestDTO;
import com.visitedplaces.dto.response.PlaceResponseDTO;
import com.visitedplaces.entity.Place;
import org.mapstruct.*;

/**
 * MapStruct mapper for Place entity.
 *
 * Responsibilities:
 * - Converts Place entity to PlaceResponseDTO (including the embedded BrandSummary).
 * - Converts PlaceRequestDTO to Place entity for creation.
 * - Applies partial updates from PlaceRequestDTO to an existing Place entity.
 *
 * Design decisions:
 * - brand.id and brand.name are mapped to the embedded BrandSummary.
 * - user, id, createdAt, updatedAt are excluded on creation (set by JPA/Security context).
 * - brandId from the request DTO is NOT mapped here — the service resolves
 *   the Brand entity by ID and sets it on the Place before saving.
 */
@Mapper(componentModel = "spring")
public interface PlaceMapper {

    /**
     * Maps a Place entity to a PlaceResponseDTO.
     * Extracts brand.id and brand.name into the embedded BrandSummary.
     */
    @Mapping(target = "brand.id", source = "brand.id")
    @Mapping(target = "brand.name", source = "brand.name")
    PlaceResponseDTO toResponseDTO(Place place);

    /**
     * Maps a PlaceRequestDTO to a new Place entity.
     * user, brand, id, createdAt, updatedAt are excluded:
     * - brand is resolved by the service using brandId.
     * - user is set by the service from the security context.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "brand", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Place toEntity(PlaceRequestDTO dto);

    /**
     * Applies changes from a PlaceRequestDTO to an existing Place entity.
     * Null values in the DTO are ignored to support partial updates.
     * brand is excluded here — the service updates it separately if brandId changes.
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "brand", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromDTO(PlaceRequestDTO dto, @MappingTarget Place place);
}
