package com.fiap.mechanicshop.dto.response;

import java.util.UUID;

/**
 * Response payload representing a customer.
 *
 * <p>Exposes the customer identifier and core identification/contact fields.</p>
 *
 * @param id the customer identifier
 * @param name the customer's full name (individual) or legal/trade name (company)
 * @param cpfCnpj the customer's CPF (individual) or CNPJ (company)
 * @param phone the customer's primary contact phone number
 */
public record CustomerResponseDTO(
        UUID id,
        String name,
        String cpfCnpj,
        String phone
) {
}
