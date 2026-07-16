package com.visitedplaces.service;

import com.visitedplaces.dto.request.PlaceRequestDTO;
import com.visitedplaces.dto.response.PagedResponse;
import com.visitedplaces.dto.response.PlaceResponseDTO;
import com.visitedplaces.entity.*;
import com.visitedplaces.exception.ResourceNotFoundException;
import com.visitedplaces.mapper.PlaceMapper;
import com.visitedplaces.repository.BrandRepository;
import com.visitedplaces.repository.PlaceRepository;
import com.visitedplaces.service.impl.PlaceServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

/**
 * Unit tests for PlaceServiceImpl.
 *
 * Covers:
 * - create: success, brand not found
 * - findAll: success with pagination
 * - findById: success, not found
 * - update: success, not found, brand changed
 * - delete: success, not found
 *
 * The authenticated user is mocked in the SecurityContext before each test.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PlaceServiceImpl Tests")
class PlaceServiceImplTest {

    @Mock
    private PlaceRepository placeRepository;

    @Mock
    private BrandRepository brandRepository;

    @Mock
    private PlaceMapper placeMapper;

    @InjectMocks
    private PlaceServiceImpl placeService;

    private User currentUser;
    private Brand brand;
    private Place place;
    private PlaceRequestDTO requestDTO;
    private PlaceResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        // Set up mock authenticated user in SecurityContext
        currentUser = User.builder()
                .id(1L)
                .name("Juan Perez")
                .email("juan@example.com")
                .password("encoded")
                .build();

        Authentication auth = new UsernamePasswordAuthenticationToken(
                currentUser, null, currentUser.getAuthorities());
        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(auth);
        SecurityContextHolder.setContext(securityContext);

        brand = Brand.builder()
                .id(1L)
                .name("Corona")
                .places(new ArrayList<>())
                .build();

        place = Place.builder()
                .id(1L)
                .name("Hacienda San Miguel")
                .state("Estado de Mexico")
                .category(PlaceCategory.HACIENDA)
                .visitDate(LocalDate.of(2026, 7, 1))
                .latitude(new BigDecimal("19.4326"))
                .longitude(new BigDecimal("-99.1332"))
                .notes("Great event")
                .user(currentUser)
                .brand(brand)
                .createdAt(LocalDateTime.now())
                .build();

        requestDTO = PlaceRequestDTO.builder()
                .name("Hacienda San Miguel")
                .state("Estado de Mexico")
                .category(PlaceCategory.HACIENDA)
                .brandId(1L)
                .visitDate(LocalDate.of(2026, 7, 1))
                .latitude(new BigDecimal("19.4326"))
                .longitude(new BigDecimal("-99.1332"))
                .notes("Great event")
                .build();

        responseDTO = PlaceResponseDTO.builder()
                .id(1L)
                .name("Hacienda San Miguel")
                .state("Estado de Mexico")
                .category(PlaceCategory.HACIENDA)
                .visitDate(LocalDate.of(2026, 7, 1))
                .brand(PlaceResponseDTO.BrandSummary.builder().id(1L).name("Corona").build())
                .build();
    }

    @AfterEach
    void tearDown() {
        // Clear SecurityContext after each test to avoid interference
        SecurityContextHolder.clearContext();
    }

    // =========================================================================
    // create()
    // =========================================================================

    @Nested
    @DisplayName("create()")
    class CreateTests {

        @Test
        @DisplayName("Should create a place successfully for the authenticated user")
        void shouldCreatePlaceSuccessfully() {
            // Given
            given(brandRepository.findById(1L)).willReturn(Optional.of(brand));
            given(placeMapper.toEntity(requestDTO)).willReturn(place);
            given(placeRepository.save(place)).willReturn(place);
            given(placeMapper.toResponseDTO(place)).willReturn(responseDTO);

            // When
            PlaceResponseDTO result = placeService.create(requestDTO);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("Hacienda San Miguel");
            assertThat(result.getBrand().getName()).isEqualTo("Corona");

            then(placeRepository).should().save(place);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when brand does not exist")
        void shouldThrowNotFoundWhenBrandNotFound() {
            // Given
            given(brandRepository.findById(1L)).willReturn(Optional.empty());

            // When / Then
            assertThatThrownBy(() -> placeService.create(requestDTO))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("1");

            then(placeRepository).should(never()).save(any());
        }
    }

    // =========================================================================
    // findAll()
    // =========================================================================

    @Nested
    @DisplayName("findAll()")
    class FindAllTests {

        @Test
        @DisplayName("Should return paginated places for the authenticated user")
        void shouldReturnPaginatedPlaces() {
            // Given
            Page<Place> placePage = new PageImpl<>(List.of(place), PageRequest.of(0, 10), 1);
            given(placeRepository.findAll(any(Specification.class), any(Pageable.class)))
                    .willReturn(placePage);
            given(placeMapper.toResponseDTO(place)).willReturn(responseDTO);

            // When
            PagedResponse<PlaceResponseDTO> result =
                    placeService.findAll(null, null, null, null, null, null, 0, 10);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getTotalElements()).isEqualTo(1);
            assertThat(result.getPage()).isZero();
            assertThat(result.isLast()).isTrue();
        }

        @Test
        @DisplayName("Should return empty page when user has no places")
        void shouldReturnEmptyPageWhenNoPlaces() {
            // Given
            Page<Place> emptyPage = new PageImpl<>(List.of(), PageRequest.of(0, 10), 0);
            given(placeRepository.findAll(any(Specification.class), any(Pageable.class)))
                    .willReturn(emptyPage);

            // When
            PagedResponse<PlaceResponseDTO> result =
                    placeService.findAll(null, null, null, null, null, null, 0, 10);

            // Then
            assertThat(result.getContent()).isEmpty();
            assertThat(result.getTotalElements()).isZero();
        }
    }

    // =========================================================================
    // findById()
    // =========================================================================

    @Nested
    @DisplayName("findById()")
    class FindByIdTests {

        @Test
        @DisplayName("Should return place when found and owned by user")
        void shouldReturnPlaceWhenFound() {
            // Given
            given(placeRepository.findByIdAndUser(1L, currentUser)).willReturn(Optional.of(place));
            given(placeMapper.toResponseDTO(place)).willReturn(responseDTO);

            // When
            PlaceResponseDTO result = placeService.findById(1L);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(1L);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when place not found or not owned")
        void shouldThrowNotFoundWhenPlaceNotFound() {
            // Given
            given(placeRepository.findByIdAndUser(99L, currentUser)).willReturn(Optional.empty());

            // When / Then
            assertThatThrownBy(() -> placeService.findById(99L))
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
        @DisplayName("Should update place successfully with same brand")
        void shouldUpdatePlaceSuccessfully() {
            // Given
            given(placeRepository.findByIdAndUser(1L, currentUser)).willReturn(Optional.of(place));
            given(placeRepository.save(place)).willReturn(place);
            given(placeMapper.toResponseDTO(place)).willReturn(responseDTO);

            // brand ID in request matches existing brand — no re-fetch needed
            // place.getBrand().getId() == requestDTO.getBrandId() == 1L

            // When
            PlaceResponseDTO result = placeService.update(1L, requestDTO);

            // Then
            assertThat(result).isNotNull();
            then(placeMapper).should().updateEntityFromDTO(requestDTO, place);
            then(placeRepository).should().save(place);
        }

        @Test
        @DisplayName("Should update place successfully with different brand")
        void shouldUpdatePlaceWithDifferentBrand() {
            // Given
            Brand newBrand = Brand.builder().id(2L).name("Heineken").places(new ArrayList<>()).build();
            PlaceRequestDTO updateWithNewBrand = PlaceRequestDTO.builder()
                    .name("Hacienda San Miguel")
                    .state("Estado de Mexico")
                    .category(PlaceCategory.HACIENDA)
                    .brandId(2L) // different brand
                    .visitDate(LocalDate.of(2026, 7, 1))
                    .build();

            given(placeRepository.findByIdAndUser(1L, currentUser)).willReturn(Optional.of(place));
            given(brandRepository.findById(2L)).willReturn(Optional.of(newBrand));
            given(placeRepository.save(place)).willReturn(place);
            given(placeMapper.toResponseDTO(place)).willReturn(responseDTO);

            // When
            placeService.update(1L, updateWithNewBrand);

            // Then
            then(brandRepository).should().findById(2L);
            then(placeRepository).should().save(place);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when place to update not found")
        void shouldThrowNotFoundWhenUpdatingNonExistentPlace() {
            // Given
            given(placeRepository.findByIdAndUser(99L, currentUser)).willReturn(Optional.empty());

            // When / Then
            assertThatThrownBy(() -> placeService.update(99L, requestDTO))
                    .isInstanceOf(ResourceNotFoundException.class);

            then(placeRepository).should(never()).save(any());
        }
    }

    // =========================================================================
    // delete()
    // =========================================================================

    @Nested
    @DisplayName("delete()")
    class DeleteTests {

        @Test
        @DisplayName("Should delete place successfully")
        void shouldDeletePlaceSuccessfully() {
            // Given
            given(placeRepository.existsByIdAndUser(1L, currentUser)).willReturn(true);
            willDoNothing().given(placeRepository).deleteById(1L);

            // When
            assertThatNoException().isThrownBy(() -> placeService.delete(1L));

            // Then
            then(placeRepository).should().deleteById(1L);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when deleting non-existent or unowned place")
        void shouldThrowNotFoundWhenDeletingNonExistentPlace() {
            // Given
            given(placeRepository.existsByIdAndUser(99L, currentUser)).willReturn(false);

            // When / Then
            assertThatThrownBy(() -> placeService.delete(99L))
                    .isInstanceOf(ResourceNotFoundException.class);

            then(placeRepository).should(never()).deleteById(any());
        }
    }
}
