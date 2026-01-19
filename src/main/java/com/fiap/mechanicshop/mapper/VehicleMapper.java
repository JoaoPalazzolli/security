package com.fiap.mechanicshop.mapper;

import com.fiap.mechanicshop.domain.model.Customer;
import com.fiap.mechanicshop.domain.model.Vehicle;
import com.fiap.mechanicshop.dto.request.VehicleRequestDTO;
import com.fiap.mechanicshop.dto.response.VehicleResponseDTO;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting between Vehicle entity and DTOs.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@Component
public class VehicleMapper {

    /**
     * Converts a VehicleRequestDTO to a Vehicle entity.
     *
     * @param dto the request DTO
     * @param customer the customer who owns the vehicle
     * @return the Vehicle entity
     */
    public Vehicle toEntity(VehicleRequestDTO dto, Customer customer) {
        return Vehicle.builder()
                .customer(customer)
                .plate(dto.getPlate())
                .brand(dto.getBrand())
                .model(dto.getModel())
                .year(dto.getYear())
                .build();
    }

    /**
     * Converts a Vehicle entity to a VehicleResponseDTO.
     *
     * @param vehicle the Vehicle entity
     * @return the response DTO
     */
    public VehicleResponseDTO toResponseDTO(Vehicle vehicle) {
        return VehicleResponseDTO.builder()
                .id(vehicle.getId())
                .customerId(vehicle.getCustomer().getId())
                .plate(vehicle.getPlate())
                .brand(vehicle.getBrand())
                .model(vehicle.getModel())
                .year(vehicle.getYear())
                .createdAt(vehicle.getCreatedAt())
                .updatedAt(vehicle.getUpdatedAt())
                .build();
    }

    /**
     * Updates an existing Vehicle entity with data from a VehicleRequestDTO.
     *
     * @param vehicle the Vehicle entity to update
     * @param dto the request DTO with new data
     * @param customer the customer who owns the vehicle
     */
    public void updateEntityFromDTO(Vehicle vehicle, VehicleRequestDTO dto, Customer customer) {
        vehicle.setCustomer(customer);
        vehicle.setPlate(dto.getPlate());
        vehicle.setBrand(dto.getBrand());
        vehicle.setModel(dto.getModel());
        vehicle.setYear(dto.getYear());
    }
}

