package com.fiap.mechanicshop.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * DTO for creating or updating a vehicle.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleRequestDTO {

    @NotNull(message = "Customer ID é obrigatório")
    private UUID customerId;

    @NotBlank(message = "Placa é obrigatória")
    @Pattern(regexp = "^[A-Z]{3}[0-9][0-9A-Z][0-9]{2}$",
             message = "Placa inválida. Deve seguir o padrão brasileiro: ABC1234 (antigo) ou ABC1D23 (Mercosul)")
    private String plate;

    @NotBlank(message = "Marca é obrigatória")
    @Size(max = 100, message = "Marca não pode ter mais de 100 caracteres")
    private String brand;

    @NotBlank(message = "Modelo é obrigatório")
    @Size(max = 100, message = "Modelo não pode ter mais de 100 caracteres")
    private String model;

    @NotNull(message = "Ano é obrigatório")
    @Min(value = 1900, message = "Ano deve ser maior ou igual a 1900")
    @Max(value = 2027, message = "Ano não pode ser maior que 2027")
    private Short year;
}

