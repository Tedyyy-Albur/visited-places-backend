package com.visitedplaces.dto.response;

import com.visitedplaces.entity.PlaceCategory;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Response DTO for a visited Place.
 *
 * Responsibilities:
 * - Exposes place data to the client without revealing entity internals.
 * - Embeds a lightweight BrandSummary instead of the full BrandResponseDTO
 *   to keep the payload concise while still providing brand context.
 * - Never exposes the User entity — only the owning user's ID and name.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlaceResponseDTO {

    private Long id;
    private String name;
    private String state;
    private PlaceCategory category;
    private LocalDate visitDate;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Embedded brand summary — avoids a separate round-trip to get brand info
    private BrandSummary brand;

    /**
     * Lightweight brand representation embedded inside PlaceResponseDTO.
     * Only includes the essential fields needed for display purposes.
     */
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BrandSummary {
        private Long id;
        private String name;
    }
}
