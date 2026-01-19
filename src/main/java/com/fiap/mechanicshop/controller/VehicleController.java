package com.fiap.mechanicshop.controller;

import com.fiap.mechanicshop.dto.request.VehicleRequestDTO;
import com.fiap.mechanicshop.dto.response.VehicleResponseDTO;
import com.fiap.mechanicshop.service.VehicleService;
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
 * REST controller for Vehicle operations.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/vehicles")
@RequiredArgsConstructor
@Tag(name = "Vehicles", description = "Operations for managing vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    /**
     * Creates a new vehicle.
     *
     * @param requestDTO the vehicle data
     * @return the created vehicle
     */
    @PostMapping
    @Operation(summary = "Create vehicle", description = "Creates a new vehicle associated with a customer.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Vehicle successfully created",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = VehicleResponseDTO.class))
            ),
            @ApiResponse(responseCode = "400", description = "Invalid request data",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Authentication required",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "403", description = "Forbidden - Access denied",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "409", description = "Vehicle already registered for the informed license plate",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json"))
    })
    public ResponseEntity<VehicleResponseDTO> create(@Valid @RequestBody VehicleRequestDTO requestDTO) {
        var response = vehicleService.create(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Finds a vehicle by its license plate.
     *
     * @param plate the vehicle license plate
     * @return the vehicle
     */
    @GetMapping("/{plate}")
    @Operation(summary = "Find vehicle by license plate", description = "Retrieves a vehicle by its unique license plate.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vehicle found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = VehicleResponseDTO.class))
            ),
            @ApiResponse(responseCode = "400", description = "License plate in invalid format",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Authentication required",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "403", description = "Forbidden - Access denied",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "404", description = "Vehicle not found",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json"))
    })
    public ResponseEntity<VehicleResponseDTO> findByPlate(
            @Parameter(description = "Vehicle license plate", example = "ABC1D23")
            @PathVariable String plate) {
        var response = vehicleService.findByPlate(plate);
        return ResponseEntity.ok(response);
    }

    /**
     * Finds all vehicles or vehicles by customer ID if provided.
     *
     * @param customerId optional customer ID filter
     * @return list of vehicles
     */
    @GetMapping
    @Operation(summary = "List vehicles", description = "Lists all registered vehicles, or filters by customer when the customer ID is provided.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vehicle list returned successfully",
                    content = @Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = VehicleResponseDTO.class)))
            ),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Authentication required",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "403", description = "Forbidden - Access denied",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json"))
    })
    public ResponseEntity<List<VehicleResponseDTO>> findAll(
            @Parameter(description = "Customer identifier used to filter vehicles")
            @RequestParam(required = false) UUID customerId) {
        var response = customerId != null
                ? vehicleService.findByCustomerId(customerId)
                : vehicleService.findAll();
        return ResponseEntity.ok(response);
    }

    /**
     * Updates an existing vehicle.
     *
     * @param plate the vehicle license plate
     * @param requestDTO the updated vehicle data
     * @return the updated vehicle
     */
    @PutMapping("/{plate}")
    @Operation(summary = "Update vehicle", description = "Updates an existing vehicle identified by its license plate.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vehicle successfully updated",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = VehicleResponseDTO.class))
            ),
            @ApiResponse(responseCode = "400", description = "Invalid request data",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Authentication required",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "403", description = "Forbidden - Access denied",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "404", description = "Vehicle not found",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json"))
    })
    public ResponseEntity<VehicleResponseDTO> update(
            @Parameter(description = "Vehicle license plate", example = "ABC1D23")
            @PathVariable String plate,
            @Valid @RequestBody VehicleRequestDTO requestDTO) {
        var response = vehicleService.update(plate, requestDTO);
        return ResponseEntity.ok(response);
    }

    /**
     * Deletes a vehicle by its license plate.
     *
     * @param plate the vehicle license plate
     * @return no content
     */
    @DeleteMapping("/{plate}")
    @Operation(summary = "Delete vehicle", description = "Deletes a vehicle from the registry by its license plate.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Vehicle successfully deleted"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Authentication required",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "403", description = "Forbidden - Access denied",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "404", description = "Vehicle not found",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json"))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Vehicle license plate", example = "ABC1D23")
            @PathVariable String plate) {
        vehicleService.delete(plate);
        return ResponseEntity.noContent().build();
    }
}
