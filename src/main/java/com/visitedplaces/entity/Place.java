package com.visitedplaces.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represents a visited place registered by a user.
 *
 * Responsibilities:
 * - Stores all details about a specific visit: location, category, brand, date, coordinates, notes.
 * - Belongs to a single User (owner) — data isolation is enforced at the service layer.
 * - References a Brand (the invited brand at the visit).
 *
 * Dependencies: User (owner), Brand (invited brand).
 *
 * Design decisions:
 * - Coordinates use BigDecimal for precise geographic storage (not double/float).
 * - visitDate is LocalDate (date only, no time) since the use case only requires the day.
 * - category is stored as a String (EnumType.STRING) for readability in the DB.
 * - Soft delete is NOT implemented; records are hard-deleted on request.
 */
@Entity
@Table(
    name = "places",
    indexes = {
        @Index(name = "idx_places_user_id", columnList = "user_id"),
        @Index(name = "idx_places_brand_id", columnList = "brand_id"),
        @Index(name = "idx_places_state", columnList = "state"),
        @Index(name = "idx_places_visit_date", columnList = "visit_date"),
        @Index(name = "idx_places_category", columnList = "category")
    }
)
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Place {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Place name is required")
    @Size(min = 2, max = 200, message = "Place name must be between 2 and 200 characters")
    @Column(nullable = false, length = 200)
    private String name;

    @NotBlank(message = "State is required")
    @Size(min = 2, max = 100, message = "State must be between 2 and 100 characters")
    @Column(nullable = false, length = 100)
    private String state;

    @NotNull(message = "Category is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PlaceCategory category;

    @NotNull(message = "Visit date is required")
    @PastOrPresent(message = "Visit date cannot be in the future")
    @Column(name = "visit_date", nullable = false)
    private LocalDate visitDate;

    @DecimalMin(value = "-90.0", message = "Latitude must be >= -90")
    @DecimalMax(value = "90.0", message = "Latitude must be <= 90")
    @Column(precision = 10, scale = 7)
    private BigDecimal latitude;

    @DecimalMin(value = "-180.0", message = "Longitude must be >= -180")
    @DecimalMax(value = "180.0", message = "Longitude must be <= 180")
    @Column(precision = 11, scale = 7)
    private BigDecimal longitude;

    @Size(max = 1000, message = "Notes must not exceed 1000 characters")
    @Column(length = 1000)
    private String notes;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // --- Relationships ---

    @NotNull(message = "User owner is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false,
        foreignKey = @ForeignKey(name = "fk_places_user"))
    private User user;

    @NotNull(message = "Brand is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "brand_id", nullable = false,
        foreignKey = @ForeignKey(name = "fk_places_brand"))
    private Brand brand;
}
