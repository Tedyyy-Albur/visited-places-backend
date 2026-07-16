package com.visitedplaces.dto.response;

import lombok.*;

import java.time.LocalDateTime;

/**
 * Response DTO for Brand.
 *
 * Responsibilities:
 * - Exposes brand data to the client without revealing entity internals.
 * - Includes the total number of places associated with this brand
 *   so clients can display usage statistics.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BrandResponseDTO {

    private Long id;
    private String name;
    private String description;
    private int totalPlaces;
    private LocalDateTime createdAt;
}
