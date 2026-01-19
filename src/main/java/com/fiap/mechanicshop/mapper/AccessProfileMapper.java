package com.fiap.mechanicshop.mapper;

import com.fiap.mechanicshop.domain.model.AccessProfile;
import com.fiap.mechanicshop.dto.request.AccessProfileRequestDTO;
import com.fiap.mechanicshop.dto.response.AccessProfileResponseDTO;

import java.util.List;

/**
 * Mapper utility for converting between {@link AccessProfile} domain models and access profile DTOs.
 *
 * <p>This class provides static mapping methods to:
 * <ul>
 *   <li>Convert {@link AccessProfileRequestDTO} into an {@link AccessProfile} entity</li>
 *   <li>Convert an {@link AccessProfile} entity into an {@link AccessProfileResponseDTO} DTO</li>
 *   <li>Convert a list of {@link AccessProfile} entities into a list of {@link AccessProfileResponseDTO}</li>
 * </ul>
 * </p>
 *
 * <p><b>Validation:</b> Methods throw {@link IllegalArgumentException} for null inputs, and
 * {@link #toListResponse(List)} also rejects empty lists.</p>
 */
public class AccessProfileMapper {

    /**
     * Converts an {@link AccessProfileRequestDTO} DTO into an {@link AccessProfile} entity.
     *
     * @param accessProfileRequestDTO the request payload containing permission flags
     * @return a new {@link AccessProfile} populated from the request
     * @throws IllegalArgumentException if {@code accessProfileRequest} is null
     */
    public static AccessProfile toEntity(AccessProfileRequestDTO accessProfileRequestDTO) {
        if (accessProfileRequestDTO == null) {
            throw new IllegalArgumentException("AccessProfileRequest cannot be null");
        }

        AccessProfile accessProfile = new AccessProfile();
        accessProfile.setMenu(accessProfileRequestDTO.menu());
        accessProfile.setVehicle(accessProfileRequestDTO.vehicle());
        accessProfile.setCustomer(accessProfileRequestDTO.customer());
        accessProfile.setUser(accessProfileRequestDTO.user());
        accessProfile.setVehiclePart(accessProfileRequestDTO.vehiclePart());
        accessProfile.setOrder(accessProfileRequestDTO.order());
        accessProfile.setServiceOrder(accessProfileRequestDTO.serviceOrder());

        return accessProfile;
    }

    /**
     * Converts an {@link AccessProfile} entity into an {@link AccessProfileResponseDTO} DTO.
     *
     * @param accessProfile the domain model to convert
     * @return the corresponding {@link AccessProfileResponseDTO}
     * @throws IllegalArgumentException if {@code accessProfile} is null
     */
    public static AccessProfileResponseDTO toResponse(AccessProfile accessProfile) {
        if (accessProfile == null) {
            throw new IllegalArgumentException("AccessProfile cannot be null");
        }

        return new AccessProfileResponseDTO(
                accessProfile.getProfileId(),
                accessProfile.getMenu(),
                accessProfile.getVehicle(),
                accessProfile.getUser(),
                accessProfile.getVehiclePart(),
                accessProfile.getOrder(),
                accessProfile.getServiceOrder(),
                accessProfile.getCustomer()
        );
    }

    /**
     * Converts a list of {@link AccessProfile} entities into a list of {@link AccessProfileResponseDTO} DTOs.
     *
     * @param accessProfile the list of access profiles to convert
     * @return a list of {@link AccessProfileResponseDTO}
     * @throws IllegalArgumentException if {@code accessProfile} is null or empty
     */
    public static List<AccessProfileResponseDTO> toListResponse(List<AccessProfile> accessProfile) {
        if (accessProfile == null || accessProfile.isEmpty()) {
            throw new IllegalArgumentException("AccessProfile cannot be null or empty");
        }

        return accessProfile.stream()
                .map(AccessProfileMapper::toResponse)
                .toList();
    }

    public static AccessProfile updateEntityFromDTO(AccessProfile accessProfile, AccessProfileRequestDTO dto) {
        var entity = toEntity(dto);
        entity.setProfileId(accessProfile.getProfileId());
        entity.setProfile(accessProfile.getProfile());

        return entity;
    }
}
