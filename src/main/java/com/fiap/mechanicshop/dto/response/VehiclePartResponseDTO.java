package com.fiap.mechanicshop.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;
/**
 * DTO for vehicle part response.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehiclePartResponseDTO {
    private UUID id;
    private String name;
    private Integer stockQuantity;
    private BigDecimal baseValue;
}