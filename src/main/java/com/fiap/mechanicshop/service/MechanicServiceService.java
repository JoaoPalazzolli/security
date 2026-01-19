package com.fiap.mechanicshop.service;

import com.fiap.mechanicshop.dto.request.ServiceRequestDTO;
import com.fiap.mechanicshop.dto.response.ServiceResponseDTO;
import com.fiap.mechanicshop.exception.ResourceNotFoundException;
import com.fiap.mechanicshop.exception.ServiceException;
import com.fiap.mechanicshop.mapper.ServiceMapper;
import com.fiap.mechanicshop.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Service for Mechanic Service operations.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MechanicServiceService {

    private final ServiceRepository serviceRepository;
    private final ServiceMapper serviceMapper;

    /**
     * Creates a new service in the system.
     *
     * @param requestDTO the service data to create
     * @return the created service data
     * @throws ServiceException if the service name is already registered
     */
    @Transactional
    public ServiceResponseDTO create(ServiceRequestDTO requestDTO) {
        log.info("Creating service: {}", requestDTO.getName());

        validateNameUniqueness(requestDTO.getName());

        var service = serviceMapper.toEntity(requestDTO);
        var savedService = serviceRepository.save(service);

        log.info("Service created successfully. ID: {}", savedService.getId());
        return serviceMapper.toResponseDTO(savedService);
    }

    /**
     * Finds a service by its unique identifier.
     *
     * @param id the service ID
     * @return the service data
     * @throws ResourceNotFoundException if the service is not found
     */
    @Transactional(readOnly = true)
    public ServiceResponseDTO findById(UUID id) {
        log.info("Finding service by ID: {}", id);

        var service = serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service", "id", id));

        return serviceMapper.toResponseDTO(service);
    }

    /**
     * Retrieves all services registered in the system.
     *
     * @return list of all services
     */
    @Transactional(readOnly = true)
    public List<ServiceResponseDTO> findAll() {
        log.info("Finding all services");

        return serviceRepository.findAll()
                .stream()
                .map(serviceMapper::toResponseDTO)
                .toList();
    }

    /**
     * Updates an existing service's information.
     *
     * @param id the service ID to update
     * @param requestDTO the new service data
     * @return the updated service data
     * @throws ResourceNotFoundException if the service is not found
     * @throws ServiceException if the new name is already registered
     */
    @Transactional
    public ServiceResponseDTO update(UUID id, ServiceRequestDTO requestDTO) {
        log.info("Updating service ID: {}", id);

        var service = serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service", "id", id));

        validateNameUniquenessForUpdate(requestDTO.getName(), id);

        serviceMapper.updateEntityFromDTO(service, requestDTO);
        var updatedService = serviceRepository.save(service);

        log.info("Service updated successfully. ID: {}", updatedService.getId());
        return serviceMapper.toResponseDTO(updatedService);
    }

    /**
     * Deletes a service from the system.
     *
     * @param id the service ID to delete
     * @throws ResourceNotFoundException if the service is not found
     */
    @Transactional
    public void delete(UUID id) {
        log.info("Deleting service ID: {}", id);

        if (!serviceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Service", "id", id);
        }

        serviceRepository.deleteById(id);
        log.info("Service deleted successfully. ID: {}", id);
    }

    /**
     * Retrieves services filtered by name using a case-insensitive LIKE search.
     *
     * @param name the (partial) service name to search for
     * @return list of services whose names contain the given text, ignoring case
     */
    @Transactional(readOnly = true)
    public List<ServiceResponseDTO> findByName(String name) {
        log.info("Finding services by name like (case-insensitive): {}", name);

        return serviceRepository.findByNameContainingIgnoreCase(name)
                .stream()
                .map(serviceMapper::toResponseDTO)
                .toList();
    }

    private void validateNameUniqueness(String name) {
        if (serviceRepository.existsByNameIgnoreCase(name)) {
            throw new ServiceException("Nome do serviço já cadastrado");
        }
    }

    private void validateNameUniquenessForUpdate(String name, UUID serviceId) {
        if (serviceRepository.existsByNameAndIdNot(name, serviceId)) {
            throw new ServiceException("Nome do serviço já cadastrado");
        }
    }
}
