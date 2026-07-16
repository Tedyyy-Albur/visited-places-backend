package com.visitedplaces.dto.request;

import com.visitedplaces.entity.PlaceCategory;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Request DTO for creating or updating a visited Place.
 *
 * Responsibilities:
 * - Carries all the data needed to register or modify a visited place.
 * - Applies Bean Validation constraints before reaching the service layer.
 *
 * Design decision: brandId is a Long reference (not an embedded object)
 * so the client simply provides the ID of an existing brand.
 * Coordinates are optional — a place can be registered without GPS data.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlaceRequestDTO {

    @NotBlank(message = "Place name is required")
    @Size(min = 2, max = 200, message = "Place name must be between 2 and 200 characters")
    private String name;

    @NotBlank(message = "State is required")
    @Size(min = 2, max = 100, message = "State must be between 2 and 100 characters")
    private String state;

    @NotNull(message = "Category is required")
    private PlaceCategory category;

    @NotNull(message = "Brand ID is required")
    @Positive(message = "Brand ID must be a positive number")
    private Long brandId;

    @NotNull(message = "Visit date is required")
    @PastOrPresent(message = "Visit date cannot be in the future")
    private LocalDate visitDate;

    @DecimalMin(value = "-90.0", message = "Latitude must be >= -90")
    @DecimalMax(value = "90.0", message = "Latitude must be <= 90")
    private BigDecimal latitude;

    @DecimalMin(value = "-180.0", message = "Longitude must be >= -180")
    @DecimalMax(value = "180.0", message = "Longitude must be <= 180")
    private BigDecimal longitude;

    @Size(max = 1000, message = "Notes must not exceed 1000 characters")
    private String notes;
}
