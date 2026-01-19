package com.fiap.mechanicshop.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * DTO for vehicle response.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleResponseDTO {

    private UUID id;
    private UUID customerId;
    private String plate;
    private String brand;
    private String model;
    private Short year;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}

