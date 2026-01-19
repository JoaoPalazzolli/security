package com.fiap.mechanicshop.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO for creating or updating a vehicle part.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehiclePartRequestDTO {

    @NotBlank(message = "Nome é obrigatório")
    @Size(max = 200, message = "Nome não pode ter mais de 200 caracteres")
    private String name;

    @NotNull(message = "Quantidade em estoque é obrigatória")
    @Min(value = 0, message = "Quantidade em estoque não pode ser negativa")
    private Integer stockQuantity;

    @NotNull(message = "Valor base é obrigatório")
    @DecimalMin(value = "0.01", message = "Valor base deve ser maior que zero")
    @Digits(integer = 8, fraction = 2, message = "Valor base deve ter no máximo 8 dígitos inteiros e 2 decimais")
    private BigDecimal baseValue;
}

