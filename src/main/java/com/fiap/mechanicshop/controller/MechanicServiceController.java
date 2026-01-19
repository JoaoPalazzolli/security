package com.fiap.mechanicshop.controller;

import com.fiap.mechanicshop.dto.request.ServiceRequestDTO;
import com.fiap.mechanicshop.dto.response.ServiceResponseDTO;
import com.fiap.mechanicshop.service.MechanicServiceService;
import io.swagger.v3.oas.annotations.Operation;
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
 * REST Controller for Service operations.
 *
 * @author Mechanic Shop Team.
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/services")
@RequiredArgsConstructor
@Tag(name = "Services", description = "API for managing mechanic shop services")
public class MechanicServiceController {

    private final MechanicServiceService mechanicService;

    /**
     * Creates a new service.
     *
     * @param requestDTO the service data
     * @return the created service
     */
    @Operation(summary = "Create a new service", description = "Creates a new service in the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Service created successfully",
                    content = @Content(schema = @Schema(implementation = ServiceResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Authentication required"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Access denied"),
            @ApiResponse(responseCode = "409", description = "Service name already exists")
    })
    @PostMapping
    public ResponseEntity<ServiceResponseDTO> create(@Valid @RequestBody ServiceRequestDTO requestDTO) {
        ServiceResponseDTO response = mechanicService.create(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Retrieves a service by ID.
     *
     * @param id the service ID
     * @return the service data
     */
    @Operation(summary = "Get service by ID", description = "Retrieves a service by its unique identifier")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Service found",
                    content = @Content(schema = @Schema(implementation = ServiceResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Authentication required"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Access denied"),
            @ApiResponse(responseCode = "404", description = "Service not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ServiceResponseDTO> findById(@PathVariable UUID id) {
        ServiceResponseDTO response = mechanicService.findById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves all services, optionally filtered by name using a case-insensitive LIKE search.
     *
     * @param name optional (partial) name to filter services
     * @return list of services
     */
    @Operation(summary = "Get all services", description = "Retrieves all services registered in the system. Optionally filters by name.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Services retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Authentication required"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Access denied")
    })
    @GetMapping
    public ResponseEntity<List<ServiceResponseDTO>> findAll(@RequestParam(required = false) String name) {
        List<ServiceResponseDTO> response;

        if (name != null && !name.isBlank()) {
            response = mechanicService.findByName(name);
        } else {
            response = mechanicService.findAll();
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Updates an existing service.
     *
     * @param id the service ID
     * @param requestDTO the updated service data
     * @return the updated service
     */
    @Operation(summary = "Update service", description = "Updates an existing service's information")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Service updated successfully",
                    content = @Content(schema = @Schema(implementation = ServiceResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Authentication required"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Access denied"),
            @ApiResponse(responseCode = "404", description = "Service not found"),
            @ApiResponse(responseCode = "409", description = "Service name already exists")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ServiceResponseDTO> update(
            @PathVariable UUID id,
            @Valid @RequestBody ServiceRequestDTO requestDTO) {
        ServiceResponseDTO response = mechanicService.update(id, requestDTO);
        return ResponseEntity.ok(response);
    }

    /**
     * Deletes a service.
     *
     * @param id the service ID
     * @return no content
     */
    @Operation(summary = "Delete service", description = "Deletes a service from the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Service deleted successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Authentication required"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Access denied"),
            @ApiResponse(responseCode = "404", description = "Service not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        mechanicService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
