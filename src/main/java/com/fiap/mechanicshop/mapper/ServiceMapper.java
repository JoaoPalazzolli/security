package com.fiap.mechanicshop.mapper;

import com.fiap.mechanicshop.domain.model.Service;
import com.fiap.mechanicshop.dto.request.ServiceRequestDTO;
import com.fiap.mechanicshop.dto.response.ServiceResponseDTO;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting between Service entity and DTOs.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@Component
public class ServiceMapper {

    /**
     * Converts a ServiceRequestDTO to Service entity.
     *
     * @param dto the request DTO
     * @return the Service entity
     */
    public Service toEntity(ServiceRequestDTO dto) {
        return Service.builder()
                .name(dto.getName())
                .baseValue(dto.getBaseValue())
                .build();
    }

    /**
     * Converts a Service entity to ServiceResponseDTO.
     *
     * @param service the entity
     * @return the response DTO
     */
    public ServiceResponseDTO toResponseDTO(Service service) {
        return ServiceResponseDTO.builder()
                .id(service.getId())
                .name(service.getName())
                .baseValue(service.getBaseValue())
                .build();
    }

    /**
     * Updates an existing Service entity from a ServiceRequestDTO.
     *
     * @param service the entity to update
     * @param dto the request DTO with new data
     */
    public void updateEntityFromDTO(Service service, ServiceRequestDTO dto) {
        if (dto.getName() != null) {
            service.setName(dto.getName());
        }
        if (dto.getBaseValue() != null) {
            service.setBaseValue(dto.getBaseValue());
        }
    }
}

