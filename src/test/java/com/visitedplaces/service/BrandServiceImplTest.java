package com.visitedplaces.service;

import com.visitedplaces.dto.request.BrandRequestDTO;
import com.visitedplaces.dto.response.BrandResponseDTO;
import com.visitedplaces.entity.Brand;
import com.visitedplaces.exception.DuplicateResourceException;
import com.visitedplaces.exception.ResourceNotFoundException;
import com.visitedplaces.mapper.BrandMapper;
import com.visitedplaces.repository.BrandRepository;
import com.visitedplaces.service.impl.BrandServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

/**
 * Unit tests for BrandServiceImpl.
 *
 * Covers:
 * - create: success, duplicate name
 * - findAll: success
 * - findById: success, not found
 * - update: success, not found, duplicate name
 * - delete: success, not found
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("BrandServiceImpl Tests")
class BrandServiceImplTest {

    @Mock
    private BrandRepository brandRepository;

    @Mock
    private BrandMapper brandMapper;

    @InjectMocks
    private BrandServiceImpl brandService;

    private Brand brand;
    private BrandRequestDTO requestDTO;
    private BrandResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        brand = Brand.builder()
                .id(1L)
                .name("Corona")
                .description("Beer brand")
                .createdAt(LocalDateTime.now())
                .places(new ArrayList<>())
                .build();

        requestDTO = BrandRequestDTO.builder()
                .name("Corona")
                .description("Beer brand")
                .build();

        responseDTO = BrandResponseDTO.builder()
                .id(1L)
                .name("Corona")
                .description("Beer brand")
                .totalPlaces(0)
                .createdAt(LocalDateTime.now())
                .build();
    }

    // =========================================================================
    // create()
    // =========================================================================

    @Nested
    @DisplayName("create()")
    class CreateTests {

        @Test
        @DisplayName("Should create a brand successfully")
        void shouldCreateBrandSuccessfully() {
            // Given
            given(brandRepository.existsByName(requestDTO.getName())).willReturn(false);
            given(brandMapper.toEntity(requestDTO)).willReturn(brand);
            given(brandRepository.save(brand)).willReturn(brand);
            given(brandMapper.toResponseDTO(brand)).willReturn(responseDTO);

            // When
            BrandResponseDTO result = brandService.create(requestDTO);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("Corona");
            assertThat(result.getId()).isEqualTo(1L);

            then(brandRepository).should().save(brand);
        }

        @Test
        @DisplayName("Should throw DuplicateResourceException when brand name already exists")
        void shouldThrowDuplicateExceptionWhenNameExists() {
            // Given
            given(brandRepository.existsByName(requestDTO.getName())).willReturn(true);

            // When / Then
            assertThatThrownBy(() -> brandService.create(requestDTO))
                    .isInstanceOf(DuplicateResourceException.class)
                    .hasMessageContaining("Corona");

            then(brandRepository).should(never()).save(any());
        }
    }

    // =========================================================================
    // findAll()
    // =========================================================================

    @Nested
    @DisplayName("findAll()")
    class FindAllTests {

        @Test
        @DisplayName("Should return list of all brands")
        void shouldReturnAllBrands() {
            // Given
            Brand brand2 = Brand.builder().id(2L).name("Heineken").places(new ArrayList<>()).build();
            given(brandRepository.findAll()).willReturn(List.of(brand, brand2));
            given(brandMapper.toResponseDTO(brand)).willReturn(responseDTO);
            given(brandMapper.toResponseDTO(brand2)).willReturn(
                BrandResponseDTO.builder().id(2L).name("Heineken").build()
            );

            // When
            List<BrandResponseDTO> result = brandService.findAll();

            // Then
            assertThat(result).hasSize(2);
            assertThat(result).extracting(BrandResponseDTO::getName)
                    .containsExactlyInAnyOrder("Corona", "Heineken");
        }

        @Test
        @DisplayName("Should return empty list when no brands exist")
        void shouldReturnEmptyListWhenNoBrands() {
            // Given
            given(brandRepository.findAll()).willReturn(List.of());

            // When
            List<BrandResponseDTO> result = brandService.findAll();

            // Then
            assertThat(result).isEmpty();
        }
    }

    // =========================================================================
    // findById()
    // =========================================================================

    @Nested
    @DisplayName("findById()")
    class FindByIdTests {

        @Test
        @DisplayName("Should return brand when found")
        void shouldReturnBrandWhenFound() {
            // Given
            given(brandRepository.findById(1L)).willReturn(Optional.of(brand));
            given(brandMapper.toResponseDTO(brand)).willReturn(responseDTO);

            // When
            BrandResponseDTO result = brandService.findById(1L);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(1L);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when brand not found")
        void shouldThrowNotFoundWhenBrandNotFound() {
            // Given
            given(brandRepository.findById(99L)).willReturn(Optional.empty());

            // When / Then
            assertThatThrownBy(() -> brandService.findById(99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("99");
        }
    }

    // =========================================================================
    // update()
    // =========================================================================

    @Nested
    @DisplayName("update()")
    class UpdateTests {

        @Test
        @DisplayName("Should update brand successfully")
        void shouldUpdateBrandSuccessfully() {
            // Given
            BrandRequestDTO updateRequest = BrandRequestDTO.builder()
                    .name("Corona Extra")
                    .description("Updated description")
                    .build();

            given(brandRepository.findById(1L)).willReturn(Optional.of(brand));
            given(brandRepository.existsByNameAndIdNot(updateRequest.getName(), 1L)).willReturn(false);
            given(brandRepository.save(brand)).willReturn(brand);
            given(brandMapper.toResponseDTO(brand)).willReturn(responseDTO);

            // When
            BrandResponseDTO result = brandService.update(1L, updateRequest);

            // Then
            assertThat(result).isNotNull();
            then(brandMapper).should().updateEntityFromDTO(updateRequest, brand);
            then(brandRepository).should().save(brand);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when brand to update not found")
        void shouldThrowNotFoundWhenUpdatingNonExistentBrand() {
            // Given
            given(brandRepository.findById(99L)).willReturn(Optional.empty());

            // When / Then
            assertThatThrownBy(() -> brandService.update(99L, requestDTO))
                    .isInstanceOf(ResourceNotFoundException.class);
        }

        @Test
        @DisplayName("Should throw DuplicateResourceException when updated name conflicts with another brand")
        void shouldThrowDuplicateWhenNameConflicts() {
            // Given
            BrandRequestDTO conflictRequest = BrandRequestDTO.builder().name("Heineken").build();
            given(brandRepository.findById(1L)).willReturn(Optional.of(brand));
            given(brandRepository.existsByNameAndIdNot("Heineken", 1L)).willReturn(true);

            // When / Then
            assertThatThrownBy(() -> brandService.update(1L, conflictRequest))
                    .isInstanceOf(DuplicateResourceException.class)
                    .hasMessageContaining("Heineken");
        }
    }

    // =========================================================================
    // delete()
    // =========================================================================

    @Nested
    @DisplayName("delete()")
    class DeleteTests {

        @Test
        @DisplayName("Should delete brand successfully")
        void shouldDeleteBrandSuccessfully() {
            // Given
            given(brandRepository.existsById(1L)).willReturn(true);
            willDoNothing().given(brandRepository).deleteById(1L);

            // When
            assertThatNoException().isThrownBy(() -> brandService.delete(1L));

            // Then
            then(brandRepository).should().deleteById(1L);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when deleting non-existent brand")
        void shouldThrowNotFoundWhenDeletingNonExistentBrand() {
            // Given
            given(brandRepository.existsById(99L)).willReturn(false);

            // When / Then
            assertThatThrownBy(() -> brandService.delete(99L))
                    .isInstanceOf(ResourceNotFoundException.class);

            then(brandRepository).should(never()).deleteById(any());
        }
    }
}
