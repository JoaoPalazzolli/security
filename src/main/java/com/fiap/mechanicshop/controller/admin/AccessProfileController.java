package com.fiap.mechanicshop.controller.admin;

import com.fiap.mechanicshop.dto.request.AccessProfileRequestDTO;
import com.fiap.mechanicshop.dto.response.AccessProfileResponseDTO;
import com.fiap.mechanicshop.service.AccessProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Administrative REST controller for access profile permissions.
 *
 * <p>Exposes endpoints to list access profiles, retrieve an access profile by id, and update
 * permission flags. All operations are delegated to {@link AccessProfileService}.</p>
 *
 * <p><b>Base path:</b> {@code /api/v1/admin/access-profile}</p>
 */
@RestController
@RequiredArgsConstructor
@Tag(
        name = "Admin - Access Profile",
        description = "Administrative endpoints for managing access profile permissions."
)
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/api/v1/admin/access-profile")
public class AccessProfileController {

    /**
     * Service responsible for access profile management operations.
     */
    private final AccessProfileService accessProfileService;

    /**
     * Lists all access profiles.
     *
     * @return a {@link ResponseEntity} containing a list of {@link AccessProfileResponseDTO}
     */
    @Operation(
            summary = "List access profiles",
            description = "Retrieves all access profiles."
    )
    @ApiResponse(responseCode = "200", description = "OK")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "403", description = "Forbidden")
    @GetMapping
    public ResponseEntity<List<AccessProfileResponseDTO>> findAll() {
        return ResponseEntity.ok(accessProfileService.findAll());
    }

    /**
     * Retrieves a single access profile by its identifier.
     *
     * @param id the access profile identifier
     * @return a {@link ResponseEntity} containing the {@link AccessProfileResponseDTO}
     */
    @Operation(
            summary = "Get access profile by id",
            description = "Retrieves a single access profile by its identifier."
    )
    @ApiResponse(responseCode = "200", description = "OK")
    @ApiResponse(responseCode = "400", description = "Invalid id format")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "403", description = "Forbidden")
    @ApiResponse(responseCode = "404", description = "Not found")
    @GetMapping("/{id}")
    public ResponseEntity<AccessProfileResponseDTO> findById(
            @Parameter(description = "Access profile id", required = true)
            @PathVariable("id") UUID id
    ) {
        return ResponseEntity.ok(accessProfileService.findById(id));
    }

    /**
     * Updates permission flags for an access profile.
     *
     * <p>On success, returns HTTP {@code 204 (No Content)}.</p>
     *
     * @param id the access profile identifier
     * @param request the request payload containing the new permission values
     * @return a {@link ResponseEntity} with no content
     */
    @Operation(
            summary = "Update access profile permissions",
            description = "Updates the permission flags of an access profile."
    )
    @ApiResponse(responseCode = "204", description = "Updated")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "403", description = "Forbidden")
    @ApiResponse(responseCode = "404", description = "Not found")
    @PutMapping("/{id}")
    public ResponseEntity<Void> updatePermissions(
            @Parameter(description = "Access profile id", required = true)
            @PathVariable("id") UUID id,
            @RequestBody AccessProfileRequestDTO request
    ) {
        accessProfileService.updatePermissions(id, request);
        return ResponseEntity.noContent().build();
    }
}
