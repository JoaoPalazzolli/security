package com.fiap.mechanicshop.service;

import com.fiap.mechanicshop.domain.model.AccessProfile;
import com.fiap.mechanicshop.domain.model.enums.UserRole;
import com.fiap.mechanicshop.dto.request.ProfileRequestDTO;
import com.fiap.mechanicshop.dto.response.ProfileResponseDTO;
import com.fiap.mechanicshop.exception.ConflictException;
import com.fiap.mechanicshop.exception.ResourceNotFoundException;
import com.fiap.mechanicshop.mapper.ProfileMapper;
import com.fiap.mechanicshop.repository.ProfileRepository;
import com.fiap.mechanicshop.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * Profile application service.
 *
 * <p>Provides CRUD operations for {@code Profile} resources and manages profile assignments to users.</p>
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>List and retrieve profiles</li>
 *   <li>Create profiles and initialize an associated {@link AccessProfile}</li>
 *   <li>Update profile attributes (e.g., {@code name})</li>
 *   <li>Assign and remove profiles to/from users</li>
 *   <li>Delete profiles</li>
 * </ul>
 * </p>
 *
 * <p>Error handling:
 * <ul>
 *   <li>Throws {@link ResourceNotFoundException} when a requested profile or user does not exist.</li>
 *   <li>Throws {@link ConflictException} when attempting to create a duplicate role or assign an already assigned profile.</li>
 * </ul>
 * </p>
 *
 * <p><b>Note:</b> Although the class name is {@code ProfileService}, it is a concrete Spring {@link Service}
 * implementation (not an interface).</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProfileService {

    /**
     * Repository used to manage profile persistence.
     */
    private final ProfileRepository profileRepository;

    /**
     * Repository used to manage user persistence (for profile assignments).
     */
    private final UserRepository userRepository;

    /**
     * Retrieves all profiles.
     *
     * @return a list of {@link ProfileResponseDTO}
     * @throws IllegalArgumentException if the repository returns an empty list (as enforced by the mapper)
     */
    public List<ProfileResponseDTO> findAll() {
        log.info("Finding all profiles");
        return ProfileMapper.toListResponse(profileRepository.findAll());
    }

    /**
     * Retrieves a profile by its identifier.
     *
     * @param id the profile identifier
     * @return the mapped {@link ProfileResponseDTO}
     * @throws ResourceNotFoundException if the profile does not exist
     */
    public ProfileResponseDTO findById(UUID id) {
        log.info("Finding profile by ID: {}", id);
        var profile = profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Profile", "id", id));

        return ProfileMapper.toResponse(profile);
    }

    /**
     * Creates a new profile and initializes its associated {@link AccessProfile}.
     *
     * <p>This method validates role uniqueness before persistence. The {@link AccessProfile} entity is
     * created and linked bidirectionally to the new profile.</p>
     *
     * @param request the request payload containing profile data
     * @throws IllegalArgumentException if {@code request} is invalid (as enforced by the mapper)
     * @throws ConflictException if a profile with the same role already exists
     */
    @Transactional
    public void create(ProfileRequestDTO request) {
        log.info("Creating profile with role: {}", request.name());
        validateNameUniqueness(request.name());

        var profile = ProfileMapper.toEntity(request);

        AccessProfile accessProfile = new AccessProfile();
        accessProfile.setProfile(profile);
        profile.setAccessProfile(accessProfile);

        profileRepository.save(profile);
        log.info("Profile created successfully. ID: {}", profile.getId());
    }

    /**
     * Updates the name of an existing profile.
     *
     * <p>The repository update method returns the number of affected rows. If zero rows were affected,
     * the profile does not exist.</p>
     *
     * @param id the profile identifier
     * @param request payload containing the new name
     * @throws ConflictException if a profile with the requested name already exists
     * @throws ResourceNotFoundException if the profile does not exist
     */
    @Transactional
    public void updateName(UUID id, ProfileRequestDTO request) {
        log.info("Updating profile name. ID: {}", id);
        validateNameUniqueness(request.name());

        int rows = profileRepository.updateNameById(id, request.name());

        if (rows == 0) {
            throw new ResourceNotFoundException("Profile", "id", id);
        }
        log.info("Profile name updated successfully. ID: {}", id);
    }

    /**
     * Assigns a profile to a user.
     *
     * <p>If the user already contains the profile, a {@link ConflictException} is thrown.</p>
     *
     * @param id the profile identifier
     * @param userId the user identifier
     * @throws ResourceNotFoundException if the profile or user does not exist
     * @throws ConflictException if the profile is already assigned to the user
     */
    @Transactional
    public void addProfileToUser(UUID id, UUID userId) {
        log.info("Assigning profile to user. Profile ID: {}, User ID: {}", id, userId);

        if (profileRepository.existsByIdAndUsersId(id, userId)) {
            throw new ConflictException("Perfil com o id " + id + " já está atribuído ao usuário " + userId);
        }

        var profile = profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Profile", "id", id));

        var user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        user.getProfiles().add(profile);
        log.info("Profile assigned successfully. Profile ID: {}, User ID: {}", id, userId);
    }

    /**
     * Removes a profile assignment from a user.
     *
     * @param id the profile identifier
     * @param userId the user identifier
     * @throws ResourceNotFoundException if the user does not have the profile, or if the profile/user does not exist
     */
    @Transactional
    public void deleteProfileToUser(UUID id, UUID userId) {
        log.info("Removing profile from user. Profile ID: {}, User ID: {}", id, userId);

        if (!profileRepository.existsByIdAndUsersId(id, userId)) {
            throw new ResourceNotFoundException("Usuário " + userId + " não possui o perfil " + id);
        }

        var profile = profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Profile", "id", id));

        var user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        user.getProfiles().remove(profile);
        log.info("Profile removed successfully. Profile ID: {}, User ID: {}", id, userId);
    }

    /**
     * Deletes a profile by its identifier.
     *
     * @param profileId the profile identifier
     * @throws ResourceNotFoundException if the profile does not exist
     */
    @Transactional
    public void delete(UUID profileId) {
        log.info("Deleting profile. ID: {}", profileId);
        var profile = profileRepository.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("Perfil com o id " + profileId + " não encontrado"));

        profileRepository.delete(profile);
        log.info("Profile deleted successfully. ID: {}", profileId);
    }

    /**
     * Validates that no profile exists with the given role name.
     *
     * @param name the role name to validate
     * @throws ConflictException if a profile already exists with the given role name
     */
    private void validateNameUniqueness(UserRole name) {
        if (profileRepository.existsByName(name)) {
            throw new ConflictException("Profile", "name", name.name());
        }
    }
}
