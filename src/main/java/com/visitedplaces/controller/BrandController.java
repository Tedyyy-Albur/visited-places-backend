package com.visitedplaces.controller;

import com.visitedplaces.dto.request.BrandRequestDTO;
import com.visitedplaces.dto.response.ApiResponse;
import com.visitedplaces.dto.response.BrandResponseDTO;
import com.visitedplaces.service.BrandService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for brand management endpoints.
 *
 * Responsibilities:
 * - Expose CRUD endpoints for brands.
 * - Validate incoming requests via @Valid.
 * - Delegate all logic to BrandService.
 * - Return consistent ApiResponse wrappers.
 *
 * All endpoints require a valid JWT (secured in SecurityConfig).
 * Base path: /brands
 */
@RestController
@RequestMapping("/brands")
@RequiredArgsConstructor
@Tag(name = "Brands", description = "Manage brands (marcas) associated with visited places")
@SecurityRequirement(name = "bearerAuth")
public class BrandController {

    private final BrandService brandService;

    @Operation(summary = "Create a new brand")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201",
            description = "Brand created successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Brand name already exists")
    })
    @PostMapping
    public ResponseEntity<ApiResponse<BrandResponseDTO>> create(
            @Valid @RequestBody BrandRequestDTO request) {

        BrandResponseDTO brand = brandService.create(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Brand created successfully", brand));
    }

    @Operation(summary = "List all brands")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "200",
        description = "Brands retrieved successfully"
    )
    @GetMapping
    public ResponseEntity<ApiResponse<List<BrandResponseDTO>>> findAll() {
        List<BrandResponseDTO> brands = brandService.findAll();
        return ResponseEntity.ok(ApiResponse.success("Brands retrieved successfully", brands));
    }

    @Operation(summary = "Get a brand by ID")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Brand found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Brand not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BrandResponseDTO>> findById(
            @Parameter(description = "Brand ID", required = true)
            @PathVariable Long id) {

        BrandResponseDTO brand = brandService.findById(id);
        return ResponseEntity.ok(ApiResponse.success("Brand retrieved successfully", brand));
    }

    @Operation(summary = "Update a brand")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Brand updated successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Brand not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Brand name already exists")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BrandResponseDTO>> update(
            @Parameter(description = "Brand ID", required = true)
            @PathVariable Long id,
            @Valid @RequestBody BrandRequestDTO request) {

        BrandResponseDTO brand = brandService.update(id, request);
        return ResponseEntity.ok(ApiResponse.success("Brand updated successfully", brand));
    }

    @Operation(summary = "Delete a brand")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Brand deleted successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Brand not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @Parameter(description = "Brand ID", required = true)
            @PathVariable Long id) {

        brandService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Brand deleted successfully"));
    }
}
