package com.visitedplaces.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Enables JPA Auditing for automatic population of
 * @CreatedDate and @LastModifiedDate fields across all entities.
 */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}
