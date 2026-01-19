package com.fiap.mechanicshop.mapper;

import com.fiap.mechanicshop.domain.model.Profile;
import com.fiap.mechanicshop.dto.request.ProfileRequestDTO;
import com.fiap.mechanicshop.dto.response.ProfileResponseDTO;

import java.util.List;

/**
 * Mapper utility for converting between {@link Profile} domain models and profile DTOs.
 *
 * <p>This class provides static mapping methods to:
 * <ul>
 *   <li>Convert a {@link ProfileRequestDTO} into a {@link Profile} entity</li>
 *   <li>Convert a {@link Profile} entity into a {@link ProfileResponseDTO} DTO</li>
 *   <li>Convert a list of {@link Profile} entities into a list of {@link ProfileResponseDTO} DTOs</li>
 * </ul>
 * </p>
 *
 * <p><b>Validation:</b> Methods throw {@link IllegalArgumentException} when inputs are {@code null}
 * and, for list mapping, when the list is empty.</p>
 */
public class ProfileMapper {

    /**
     * Converts a {@link ProfileRequestDTO} into a {@link Profile} entity.
     *
     * @param request the request payload
     * @return a new {@link Profile} entity populated with request data
     * @throws IllegalArgumentException if {@code request} is null
     */
    public static Profile toEntity(ProfileRequestDTO request) {
        if (request == null) {
            throw new IllegalArgumentException("profileRequest cannot be null");
        }

        Profile profile = new Profile();
        profile.setName(request.name());

        return profile;
    }

    /**
     * Converts a {@link Profile} entity into a {@link ProfileResponseDTO} DTO.
     *
     * @param profile the profile entity
     * @return the mapped {@link ProfileResponseDTO}
     * @throws IllegalArgumentException if {@code profile} is null
     */
    public static ProfileResponseDTO toResponse(Profile profile) {
        if (profile == null) {
            throw new IllegalArgumentException("profile cannot be null");
        }

        return new ProfileResponseDTO(
                profile.getId(),
                profile.getName()
        );
    }

    /**
     * Converts a list of {@link Profile} entities into a list of {@link ProfileResponseDTO} DTOs.
     *
     * @param profile the list of profile entities
     * @return the list of mapped {@link ProfileResponseDTO} DTOs
     * @throws IllegalArgumentException if {@code profile} is null or empty
     */
    public static List<ProfileResponseDTO> toListResponse(List<Profile> profile) {
        if (profile == null || profile.isEmpty()) {
            throw new IllegalArgumentException("profile cannot be null or empty");
        }

        return profile.stream().map(ProfileMapper::toResponse).toList();
    }

}
