package com.fiap.mechanicshop.controller.admin;

import com.fiap.mechanicshop.dto.request.ProfileRequestDTO;
import com.fiap.mechanicshop.dto.response.ProfileResponseDTO;
import com.fiap.mechanicshop.service.ProfileService;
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
 * Administrative REST controller for managing profiles and profile assignments.
 *
 * <p>Exposes endpoints to list profiles, retrieve a profile by id, create new profiles, update
 * profile attributes, assign/remove profiles to/from users, and delete profiles.</p>
 *
 * <p>All operations are delegated to {@link ProfileService}. This controller focuses on request
 * wiring and HTTP responses, while the service layer encapsulates business rules.</p>
 *
 * <p><b>Base path:</b> {@code /api/v1/admin/profile}</p>
 */
@RestController
@RequiredArgsConstructor
@Tag(
        name = "Admin - Profile",
        description = "Administrative endpoints for managing profiles and assigning them to users."
)
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/api/v1/admin/profile")
public class ProfileController {

    /**
     * Service responsible for profile management and profile-user assignments.
     */
    private final ProfileService profileService;

    /**
     * Retrieves all profiles.
     *
     * @return a {@link ResponseEntity} containing a list of {@link ProfileResponseDTO}
     */
    @Operation(summary = "List profiles", description = "Retrieves all profiles.")
    @ApiResponse(responseCode = "200", description = "OK")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "403", description = "Forbidden")
    @GetMapping
    public ResponseEntity<List<ProfileResponseDTO>> findAll() {
        return ResponseEntity.ok(profileService.findAll());
    }

    /**
     * Retrieves a single profile by its identifier.
     *
     * @param profileId the profile identifier
     * @return a {@link ResponseEntity} containing the {@link ProfileResponseDTO}
     */
    @Operation(summary = "Get profile by id", description = "Retrieves a single profile by its identifier.")
    @ApiResponse(responseCode = "200", description = "OK")
    @ApiResponse(responseCode = "400", description = "Invalid id format")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "403", description = "Forbidden")
    @ApiResponse(responseCode = "404", description = "Not found")
    @GetMapping("/{id}")
    public ResponseEntity<ProfileResponseDTO> findById(
            @Parameter(description = "Profile id", required = true)
            @PathVariable("id") UUID profileId
    ) {
        return ResponseEntity.ok(profileService.findById(profileId));
    }

    /**
     * Creates a new profile.
     *
     * @param request the request payload containing the profile data
     * @return a {@link ResponseEntity} with HTTP {@code 201 (Created)}
     */
    @Operation(summary = "Create profile", description = "Creates a new profile.")
    @ApiResponse(responseCode = "201", description = "Created")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "403", description = "Forbidden")
    @ApiResponse(responseCode = "409", description = "Conflict")
    @PostMapping
    public ResponseEntity<Void> create(@RequestBody ProfileRequestDTO request) {
        profileService.create(request);
        return ResponseEntity.status(201).build();
    }

    /**
     * Updates the name of an existing profile.
     *
     * @param profileId the profile identifier
     * @param request the request payload containing the new profile name
     * @return a {@link ResponseEntity} with HTTP {@code 204 (No Content)}
     */
    @Operation(summary = "Update profile name", description = "Updates the name of an existing profile.")
    @ApiResponse(responseCode = "204", description = "Updated")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "403", description = "Forbidden")
    @ApiResponse(responseCode = "404", description = "Not found")
    @PatchMapping("/{id}/name")
    public ResponseEntity<Void> updateName(
            @Parameter(description = "Profile id", required = true)
            @PathVariable("id") UUID profileId,
            @RequestBody ProfileRequestDTO request
    ) {
        profileService.updateName(profileId, request);
        return ResponseEntity.noContent().build();
    }

    /**
     * Assigns an existing profile to a user.
     *
     * @param profileId the profile identifier
     * @param userId the user identifier
     * @return a {@link ResponseEntity} with HTTP {@code 204 (No Content)}
     */
    @Operation(summary = "Assign profile to user", description = "Assigns an existing profile to a user.")
    @ApiResponse(responseCode = "204", description = "Assigned")
    @ApiResponse(responseCode = "400", description = "Invalid id format")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "403", description = "Forbidden")
    @ApiResponse(responseCode = "404", description = "Not found")
    @ApiResponse(responseCode = "409", description = "Already assigned")
    @PutMapping("/{id}/user/{userId}")
    public ResponseEntity<Void> addProfileToUser(
            @Parameter(description = "Profile id", required = true)
            @PathVariable("id") UUID profileId,
            @Parameter(description = "User id", required = true)
            @PathVariable("userId") UUID userId
    ) {
        profileService.addProfileToUser(profileId, userId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Removes a profile assignment from a user.
     *
     * @param profileId the profile identifier
     * @param userId the user identifier
     * @return a {@link ResponseEntity} with HTTP {@code 204 (No Content)}
     */
    @Operation(summary = "Remove profile from user", description = "Removes a profile assignment from a user.")
    @ApiResponse(responseCode = "204", description = "Removed")
    @ApiResponse(responseCode = "400", description = "Invalid id format")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "403", description = "Forbidden")
    @ApiResponse(responseCode = "404", description = "Not found")
    @DeleteMapping("/{id}/user/{userId}")
    public ResponseEntity<Void> deleteProfileToUser(
            @Parameter(description = "Profile id", required = true)
            @PathVariable("id") UUID profileId,
            @Parameter(description = "User id", required = true)
            @PathVariable("userId") UUID userId
    ) {
        profileService.deleteProfileToUser(profileId, userId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Deletes a profile by its identifier.
     *
     * @param profileId the profile identifier
     * @return a {@link ResponseEntity} with HTTP {@code 204 (No Content)}
     */
    @Operation(summary = "Delete profile", description = "Deletes a profile by its identifier.")
    @ApiResponse(responseCode = "204", description = "Deleted")
    @ApiResponse(responseCode = "400", description = "Invalid id format")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "403", description = "Forbidden")
    @ApiResponse(responseCode = "404", description = "Not found")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Profile id", required = true)
            @PathVariable("id") UUID profileId
    ) {
        profileService.delete(profileId);
        return ResponseEntity.noContent().build();
    }
}
