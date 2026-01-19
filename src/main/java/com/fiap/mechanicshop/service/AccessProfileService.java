package com.fiap.mechanicshop.service;

import com.fiap.mechanicshop.dto.request.AccessProfileRequestDTO;
import com.fiap.mechanicshop.dto.response.AccessProfileResponseDTO;
import com.fiap.mechanicshop.exception.ResourceNotFoundException;
import com.fiap.mechanicshop.mapper.AccessProfileMapper;
import com.fiap.mechanicshop.repository.AccessProfileRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * Access profile application service.
 *
 * <p>Provides read and update operations for access profile permissions. Domain entities are mapped to DTOs
 * via {@link AccessProfileMapper} and persisted through {@link AccessProfileRepository}.</p>
 *
 * <p>Supported operations:
 * <ul>
 *   <li>List all access profiles</li>
 *   <li>Retrieve an access profile by id</li>
 *   <li>Update permission flags for an access profile</li>
 * </ul>
 * </p>
 *
 * <p><b>Error handling:</b>
 * <ul>
 *   <li>Throws {@link ResourceNotFoundException} when the requested access profile does not exist.</li>
 *   <li>Relies on {@link AccessProfileMapper} to validate request payloads (may throw {@link IllegalArgumentException}).</li>
 * </ul>
 * </p>
 *
 * <p><b>Logging:</b> Emits informational logs for fetch and update operations.</p>
 *
 * <p><b>Note:</b> Although the class name is {@code AccessProfileService}, it is a concrete Spring {@link Service}
 * implementation (not an interface).</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AccessProfileService {

    /**
     * Repository used to load and persist access profiles.
     */
    private final AccessProfileRepository accessProfileRepository;

    /**
     * Retrieves all access profiles and maps them to response DTOs.
     *
     * @return a list of {@link AccessProfileResponseDTO}
     * @throws IllegalArgumentException if the mapper enforces non-empty input and the repository returns an empty list
     */
    public List<AccessProfileResponseDTO> findAll() {
        log.info("Finding all access profiles");
        return AccessProfileMapper.toListResponse(accessProfileRepository.findAll());
    }

    /**
     * Retrieves an access profile by its identifier and maps it to a response DTO.
     *
     * @param id the access profile identifier
     * @return the mapped {@link AccessProfileResponseDTO}
     * @throws ResourceNotFoundException if the access profile does not exist
     */
    public AccessProfileResponseDTO findById(UUID id) {
        log.info("Finding access profile by ID: {}", id);
        var accessProfile = accessProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AccessProfile", "id", id));

        return AccessProfileMapper.toResponse(accessProfile);
    }

    /**
     * Updates permission flags for a given access profile.
     *
     * <p>This method:
     * <ul>
     *   <li>Loads the current entity</li>
     *   <li>Applies changes from the incoming DTO via the mapper</li>
     *   <li>Persists the updated entity</li>
     * </ul>
     * </p>
     *
     * @param id the access profile identifier
     * @param request the request payload containing the new permission values
     * @throws ResourceNotFoundException if the access profile does not exist
     * @throws IllegalArgumentException if {@code request} is invalid (as enforced by the mapper)
     */
    @Transactional
    public void updatePermissions(UUID id, AccessProfileRequestDTO request) {
        log.info("Updating access profile permissions. ID: {}", id);

        var accessProfile = accessProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AccessProfile", "id", id));

        var model = AccessProfileMapper.updateEntityFromDTO(accessProfile, request);

        accessProfileRepository.save(model);
        log.info("Access profile permissions updated successfully. ID: {}", id);
    }
}
