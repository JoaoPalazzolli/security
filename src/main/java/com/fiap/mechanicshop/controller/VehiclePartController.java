package com.fiap.mechanicshop.controller;

import com.fiap.mechanicshop.dto.request.VehiclePartRequestDTO;
import com.fiap.mechanicshop.dto.response.VehiclePartResponseDTO;
import com.fiap.mechanicshop.service.VehiclePartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for VehiclePart operations.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/vehicle-parts")
@RequiredArgsConstructor
@Tag(name = "Vehicle Parts", description = "Operations for managing vehicle parts")
public class VehiclePartController {

    private final VehiclePartService vehiclePartService;

    /**
     * Creates a new vehicle part.
     *
     * @param requestDTO the vehicle part data
     * @return the created vehicle part
     */
    @PostMapping
    @Operation(summary = "Create vehicle part", description = "Creates a new vehicle part.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Vehicle part successfully created",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = VehiclePartResponseDTO.class))
            ),
            @ApiResponse(responseCode = "400", description = "Invalid request data",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json"))
    })
    public ResponseEntity<VehiclePartResponseDTO> create(@Valid @RequestBody VehiclePartRequestDTO requestDTO) {
        var response = vehiclePartService.create(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Finds a vehicle part by its ID.
     *
     * @param id the vehicle part ID
     * @return the vehicle part
     */
    @GetMapping("/{id}")
    @Operation(summary = "Find vehicle part by ID", description = "Retrieves a vehicle part by its unique identifier.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vehicle part found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = VehiclePartResponseDTO.class))
            ),
            @ApiResponse(responseCode = "404", description = "Vehicle part not found",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "400", description = "ID in invalid format",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json"))
    })
    public ResponseEntity<VehiclePartResponseDTO> findById(
            @Parameter(description = "Vehicle part identifier", example = "e7b5c8f7-1d2a-4c3e-9f8a-1234567890ab")
            @PathVariable UUID id) {
        var response = vehiclePartService.findById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Finds all vehicle parts.
     *
     * @return list of vehicle parts
     */
    @GetMapping
    @Operation(summary = "List vehicle parts", description = "Lists all registered vehicle parts.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vehicle parts list returned successfully",
                    content = @Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = VehiclePartResponseDTO.class)))
            ),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json"))
    })
    public ResponseEntity<List<VehiclePartResponseDTO>> findAll() {
        var response = vehiclePartService.findAll();
        return ResponseEntity.ok(response);
    }

    /**
     * Updates an existing vehicle part.
     *
     * @param id the vehicle part ID
     * @param requestDTO the updated vehicle part data
     * @return the updated vehicle part
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update vehicle part", description = "Updates an existing vehicle part identified by its ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vehicle part successfully updated",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = VehiclePartResponseDTO.class))
            ),
            @ApiResponse(responseCode = "400", description = "Invalid request data",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "404", description = "Vehicle part not found",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json"))
    })
    public ResponseEntity<VehiclePartResponseDTO> update(
            @Parameter(description = "Vehicle part identifier", example = "e7b5c8f7-1d2a-4c3e-9f8a-1234567890ab")
            @PathVariable UUID id,
            @Valid @RequestBody VehiclePartRequestDTO requestDTO) {
        var response = vehiclePartService.update(id, requestDTO);
        return ResponseEntity.ok(response);
    }

    /**
     * Deletes a vehicle part by its ID.
     *
     * @param id the vehicle part ID
     * @return no content
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete vehicle part", description = "Deletes a vehicle part from the registry by its ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Vehicle part successfully deleted"),
            @ApiResponse(responseCode = "404", description = "Vehicle part not found",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json"))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Vehicle part identifier", example = "e7b5c8f7-1d2a-4c3e-9f8a-1234567890ab")
            @PathVariable UUID id) {
        vehiclePartService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
