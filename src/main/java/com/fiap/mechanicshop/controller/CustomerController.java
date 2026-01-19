package com.fiap.mechanicshop.controller;

import com.fiap.mechanicshop.dto.request.CustomerRequestDTO;
import com.fiap.mechanicshop.dto.response.CustomerResponseDTO;
import com.fiap.mechanicshop.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Customer REST controller.
 *
 * <p>Delegates customer operations to {@link CustomerService}.</p>
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "Customer", description = "Customer endpoints.")
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/api/v1/customer")
public class CustomerController {

    /**
     * Service responsible for customer use cases.
     */
    private final CustomerService customerService;

    /**
     * Retrieves a customer by its identifier.
     *
     * @param id the customer identifier
     * @return a {@link ResponseEntity} containing the {@link CustomerResponseDTO}
     */
    @Operation(summary = "Get customer by id", description = "Retrieves a single customer by its identifier.")
    @ApiResponse(responseCode = "200", description = "OK")
    @ApiResponse(responseCode = "400", description = "Invalid id format")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "403", description = "Forbidden")
    @ApiResponse(responseCode = "404", description = "Not found")
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponseDTO> findById(
            @Parameter(description = "Customer id", required = true)
            @PathVariable("id") UUID id
    ) {
        return ResponseEntity.ok(customerService.findById(id));
    }

    /**
     * Creates a new customer.
     *
     * @param request the request payload containing customer data
     * @return a {@link ResponseEntity} with no content (HTTP 204)
     */
    @Operation(summary = "Create customer", description = "Creates a new customer.")
    @ApiResponse(responseCode = "201", description = "Created")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "403", description = "Forbidden")
    @ApiResponse(responseCode = "409", description = "Conflict")
    @PostMapping
    public ResponseEntity<Void> create(@Valid @RequestBody CustomerRequestDTO request) {
        customerService.create(request);
        return ResponseEntity.noContent().build();
    }

    /**
     * Updates an existing customer.
     *
     * @param id the customer identifier
     * @param request the request payload containing updated customer data
     * @return a {@link ResponseEntity} with no content (HTTP 204)
     */
    @Operation(summary = "Update customer", description = "Updates a customer by its identifier.")
    @ApiResponse(responseCode = "204", description = "Updated")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "403", description = "Forbidden")
    @ApiResponse(responseCode = "404", description = "Not found")
    @PutMapping("/{id}")
    public ResponseEntity<Void> update(
            @Parameter(description = "Customer id", required = true)
            @PathVariable("id") UUID id,
            @Valid @RequestBody CustomerRequestDTO request
    ) {
        customerService.update(id, request);
        return ResponseEntity.noContent().build();
    }

    /**
     * Deletes a customer by its identifier.
     *
     * @param id the customer identifier
     * @return a {@link ResponseEntity} with no content (HTTP 204)
     */
    @Operation(summary = "Delete customer", description = "Deletes a customer by its identifier.")
    @ApiResponse(responseCode = "204", description = "Deleted")
    @ApiResponse(responseCode = "400", description = "Invalid id format")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "403", description = "Forbidden")
    @ApiResponse(responseCode = "404", description = "Not found")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Customer id", required = true)
            @PathVariable("id") UUID id
    ) {
        customerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
