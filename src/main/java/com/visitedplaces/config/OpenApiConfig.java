package com.visitedplaces.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI / Swagger configuration.
 *
 * Responsibilities:
 * - Defines the API metadata (title, description, version).
 * - Registers the Bearer JWT security scheme so Swagger UI
 *   displays the "Authorize" button for protected endpoints.
 *
 * Usage: After logging in, copy the token and click "Authorize" in Swagger UI,
 * entering "Bearer <your-token>" to authenticate all subsequent requests.
 */
@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Visited Places API",
        description = "REST API for registering and managing visited places. "
                    + "Each user has their own private collection of visited places, "
                    + "each associated with a brand (marca invitada).",
        version = "v1.0.0",
        contact = @Contact(
            name = "Visited Places Platform",
            email = "support@visitedplaces.com"
        )
    ),
    servers = {
        @Server(url = "/", description = "Default server")
    }
)
@SecurityScheme(
    name = "bearerAuth",
    description = "JWT Bearer token. Format: Bearer <token>",
    scheme = "bearer",
    type = SecuritySchemeType.HTTP,
    bearerFormat = "JWT",
    in = SecuritySchemeIn.HEADER
)
public class OpenApiConfig {
    // Configuration is fully declarative via annotations
}
