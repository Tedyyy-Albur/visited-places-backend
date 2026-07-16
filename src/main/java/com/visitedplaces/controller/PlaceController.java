package com.visitedplaces.controller;

import com.visitedplaces.dto.request.PlaceRequestDTO;
import com.visitedplaces.dto.response.ApiResponse;
import com.visitedplaces.dto.response.PagedResponse;
import com.visitedplaces.dto.response.PlaceResponseDTO;
import com.visitedplaces.entity.PlaceCategory;
import com.visitedplaces.service.PlaceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * Controller for visited place management endpoints.
 *
 * Responsibilities:
 * - Expose CRUD endpoints for the authenticated user's visited places.
 * - Accept optional filter and pagination parameters on the list endpoint.
 * - Validate incoming requests via @Valid and @Validated.
 * - Delegate all logic to PlaceService.
 * - Return consistent ApiResponse wrappers.
 *
 * All endpoints require a valid JWT (secured in SecurityConfig).
 * The authenticated user is resolved inside PlaceService — not here.
 * Base path: /places
 */
@RestController
@RequestMapping("/places")
@RequiredArgsConstructor
@Validated
@Tag(name = "Places", description = "Manage visited places for the authenticated user")
@SecurityRequirement(name = "bearerAuth")
public class PlaceController {

    private final PlaceService placeService;

    @Operation(summary = "Register a new visited place")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201",
            description = "Place created successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Brand not found")
    })
    @PostMapping
    public ResponseEntity<ApiResponse<PlaceResponseDTO>> create(
            @Valid @RequestBody PlaceRequestDTO request) {

        PlaceResponseDTO place = placeService.create(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Place registered successfully", place));
    }

    @Operation(
        summary = "List visited places",
        description = "Returns a paginated list of the authenticated user's visited places. "
                    + "All filter parameters are optional and can be combined."
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "200",
        description = "Places retrieved successfully"
    )
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<PlaceResponseDTO>>> findAll(

            @Parameter(description = "Filter by state/city (partial match)")
            @RequestParam(required = false) String state,

            @Parameter(description = "Filter by category")
            @RequestParam(required = false) PlaceCategory category,

            @Parameter(description = "Filter by brand ID")
            @RequestParam(required = false) Long brandId,

            @Parameter(description = "Filter — visits from this date (yyyy-MM-dd, inclusive)")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate visitDateFrom,

            @Parameter(description = "Filter — visits up to this date (yyyy-MM-dd, inclusive)")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate visitDateTo,

            @Parameter(description = "Filter by place name (partial match)")
            @RequestParam(required = false) String name,

            @Parameter(description = "Zero-based page number (default: 0)")
            @RequestParam(defaultValue = "0") @Min(0) int page,

            @Parameter(description = "Number of items per page (default: 10, max: 100)")
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {

        PagedResponse<PlaceResponseDTO> response = placeService.findAll(
                state, category, brandId, visitDateFrom, visitDateTo, name, page, size);

        return ResponseEntity.ok(ApiResponse.success("Places retrieved successfully", response));
    }

    @RequestMapping(value = "all", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<PagedResponse<PlaceResponseDTO>>> findAlls(@RequestParam(defaultValue = "0") int page,@RequestParam(defaultValue = "10")int size){
        PagedResponse<PlaceResponseDTO> response = placeService.findAll(page, size);
        return ResponseEntity.ok(ApiResponse.success("Places retrieved successfully", response));
    }

    @Operation(summary = "Get a visited place by ID")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Place found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Place not found or not owned by user")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PlaceResponseDTO>> findById(
            @Parameter(description = "Place ID", required = true)
            @PathVariable Long id) {

        PlaceResponseDTO place = placeService.findById(id);
        return ResponseEntity.ok(ApiResponse.success("Place retrieved successfully", place));
    }

    @Operation(summary = "Update a visited place")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Place updated successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Place or brand not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PlaceResponseDTO>> update(
            @Parameter(description = "Place ID", required = true)
            @PathVariable Long id,
            @Valid @RequestBody PlaceRequestDTO request) {

        PlaceResponseDTO place = placeService.update(id, request);
        return ResponseEntity.ok(ApiResponse.success("Place updated successfully", place));
    }

    @Operation(summary = "Delete a visited place")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Place deleted successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Place not found or not owned by user")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @Parameter(description = "Place ID", required = true)
            @PathVariable Long id) {

        placeService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Place deleted successfully"));
    }
}
