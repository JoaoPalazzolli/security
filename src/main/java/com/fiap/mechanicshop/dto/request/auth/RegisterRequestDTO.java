package com.fiap.mechanicshop.dto.request.auth;

import com.fiap.mechanicshop.domain.model.enums.UserRole;
import jakarta.validation.constraints.*;

import java.util.Set;

/**
 * Request payload for user registration (sign-up).
 *
 * <p>The {@code documentNumber} (CPF/CNPJ) is the unique identifier used for authentication.
 * The {@code userRole} represents the set of roles/profiles to be assigned to the user at creation time.</p>
 *
 * @param name the user's full name
 * @param documentNumber the user's document number (must be unique, CPF/CNPJ) - somente números
 * @param password the user's raw password (will be hashed before persistence)
 * @param userRole the set of roles to assign to the user (one or more roles)
 */
public record RegisterRequestDTO(

        @NotBlank(message = "O nome é obrigatório.")
        @Size(min = 2, max = 200, message = "O nome deve ter entre 2 e 200 caracteres.")
        String name,

        @NotBlank(message = "O CPF/CNPJ é obrigatório.")
        @Pattern(
                regexp = "^(\\d{11}|\\d{14})$",
                message = "O CPF/CNPJ deve conter apenas números e ter 11 (CPF) ou 14 (CNPJ) dígitos."
        )
        String documentNumber,

        @NotBlank(message = "A senha é obrigatória.")
        @Size(min = 8, max = 72, message = "A senha deve ter entre 8 e 72 caracteres.")
        String password,

        @NotNull(message = "O perfil do usuário é obrigatório.")
        @NotEmpty(message = "Informe ao menos um perfil para o usuário.")
        Set<UserRole> userRole
) {
}
