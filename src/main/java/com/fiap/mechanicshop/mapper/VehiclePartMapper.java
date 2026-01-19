package com.fiap.mechanicshop.mapper;

import com.fiap.mechanicshop.domain.model.VehiclePart;
import com.fiap.mechanicshop.dto.request.VehiclePartRequestDTO;
import com.fiap.mechanicshop.dto.response.VehiclePartResponseDTO;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting between VehiclePart entity and DTOs.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@Component
public class VehiclePartMapper {

    /**
     * Converts a VehiclePartRequestDTO to a VehiclePart entity.
     *
     * @param dto the request DTO
     * @return the VehiclePart entity
     */
    public VehiclePart toEntity(VehiclePartRequestDTO dto) {
        return VehiclePart.builder()
                .name(dto.getName())
                .stockQuantity(dto.getStockQuantity())
                .baseValue(dto.getBaseValue())
                .build();
    }

    /**
     * Converts a VehiclePart entity to a VehiclePartResponseDTO.
     *
     * @param vehiclePart the VehiclePart entity
     * @return the response DTO
     */
    public VehiclePartResponseDTO toResponseDTO(VehiclePart vehiclePart) {
        return VehiclePartResponseDTO.builder()
                .id(vehiclePart.getId())
                .name(vehiclePart.getName())
                .stockQuantity(vehiclePart.getStockQuantity())
                .baseValue(vehiclePart.getBaseValue())
                .build();
    }

    /**
     * Updates an existing VehiclePart entity with data from a VehiclePartRequestDTO.
     *
     * @param vehiclePart the VehiclePart entity to update
     * @param dto the request DTO with new data
     */
    public void updateEntityFromDTO(VehiclePart vehiclePart, VehiclePartRequestDTO dto) {
        vehiclePart.setName(dto.getName());
        vehiclePart.setStockQuantity(dto.getStockQuantity());
        vehiclePart.setBaseValue(dto.getBaseValue());
    }
}

