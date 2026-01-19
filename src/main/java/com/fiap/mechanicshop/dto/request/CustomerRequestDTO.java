package com.fiap.mechanicshop.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request payload for creating or updating a customer.
 *
 * <p>Contains the customer's core identification and contact data. Bean Validation annotations
 * enforce basic constraints such as required fields, size limits, and numeric-only formats.</p>
 *
 * <p>Validation rules:
 * <ul>
 *   <li>{@code name}: required, 2 to 200 characters</li>
 *   <li>{@code cpfCnpj}: required, numeric-only, either 11 digits (CPF) or 14 digits (CNPJ)</li>
 *   <li>{@code phone}: required, numeric-only, 10 or 11 digits (with area code/DDD)</li>
 * </ul>
 * </p>
 *
 * @param name the customer's full name (individual) or legal/trade name (company)
 * @param cpfCnpj the customer's CPF (individual) or CNPJ (company), digits only
 * @param phone the customer's primary contact phone number (with DDD), digits only
 */
public record CustomerRequestDTO(

        @NotBlank(message = "O nome é obrigatório.")
        @Size(min = 2, max = 200, message = "O nome deve ter entre 2 e 200 caracteres.")
        String name,

        @NotBlank(message = "O CPF/CNPJ é obrigatório.")
        @Pattern(
                regexp = "^(\\d{11}|\\d{14})$",
                message = "O CPF/CNPJ deve conter apenas números e ter 11 (CPF) ou 14 (CNPJ) dígitos."
        )
        String cpfCnpj,

        @NotBlank(message = "O telefone é obrigatório.")
        @Pattern(
                regexp = "^\\d{10,11}$",
                message = "O telefone deve conter apenas números e ter 10 ou 11 dígitos (com DDD)."
        )
        String phone
) {
}
