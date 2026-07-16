package com.visitedplaces.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a brand (marca) that can be associated with visited places.
 *
 * Responsibilities:
 * - Stores brand identity and optional description.
 * - Acts as a reusable reference shared across multiple Place records.
 *
 * Design decision: Brand is a global entity (not scoped per user) so that
 * the same brand (e.g., "Corona") can be referenced by any user without
 * data duplication. Uniqueness is enforced by name.
 */
@Entity
@Table(
    name = "brands",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_brands_name", columnNames = "name")
    }
)
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Brand {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Brand name is required")
    @Size(min = 1, max = 100, message = "Brand name must be between 1 and 100 characters")
    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    @Column(length = 500)
    private String description;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "brand")
    @Builder.Default
    private List<Place> places = new ArrayList<>();
}
