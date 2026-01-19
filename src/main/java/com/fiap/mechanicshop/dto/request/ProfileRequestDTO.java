package com.fiap.mechanicshop.dto.request;

import com.fiap.mechanicshop.domain.model.enums.UserRole;
import jakarta.validation.constraints.NotNull;

/**
 * Request payload for creating or updating a profile.
 *
 * <p>Profiles are identified by a {@link UserRole} enum value.</p>
 *
 * @param name the profile name (enum {@link UserRole})
 */
public record ProfileRequestDTO(

        @NotNull(message = "O nome do perfil é obrigatório.")
        UserRole name
) {
}
