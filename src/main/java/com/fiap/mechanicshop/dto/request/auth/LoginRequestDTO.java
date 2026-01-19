package com.fiap.mechanicshop.dto.request.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request payload for user authentication (sign-in).
 *
 * <p>The {@code documentNumber} (CPF/CNPJ) is used as the login identifier, matching
 * {@link com.fiap.mechanicshop.domain.model.User#getUsername()}.</p>
 *
 * @param documentNumber the user's document number used to identify the account (CPF/CNPJ) - somente números
 * @param password the user's raw password used for authentication
 */
public record LoginRequestDTO(

        @NotBlank(message = "O CPF/CNPJ é obrigatório.")
        @Pattern(
                regexp = "^(\\d{11}|\\d{14})$",
                message = "O CPF/CNPJ deve conter apenas números e ter 11 (CPF) ou 14 (CNPJ) dígitos."
        )
        String documentNumber,

        @NotBlank(message = "A senha é obrigatória.")
        @Size(min = 8, max = 72, message = "A senha deve ter entre 8 e 72 caracteres.")
        String password
) {
}
