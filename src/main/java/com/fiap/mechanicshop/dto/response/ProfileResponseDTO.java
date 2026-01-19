package com.fiap.mechanicshop.dto.response;

import com.fiap.mechanicshop.domain.model.enums.UserRole;

import java.util.UUID;

/**
 * Response payload representing a profile.
 *
 * <p>Exposes the profile identifier and its {@link UserRole} name.</p>
 *
 * @param id the profile identifier
 * @param name the profile name (enum {@link UserRole})
 */
public record ProfileResponseDTO(
        UUID id,
        UserRole name
) {
}
