package com.fiap.mechanicshop.service;

import com.fiap.mechanicshop.dto.request.VehiclePartRequestDTO;
import com.fiap.mechanicshop.dto.response.VehiclePartResponseDTO;
import com.fiap.mechanicshop.exception.ResourceNotFoundException;
import com.fiap.mechanicshop.exception.VehiclePartException;
import com.fiap.mechanicshop.mapper.VehiclePartMapper;
import com.fiap.mechanicshop.repository.VehiclePartRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Service for VehiclePart operations.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VehiclePartService {

    private final VehiclePartRepository vehiclePartRepository;
    private final VehiclePartMapper vehiclePartMapper;

    /**
     * Creates a new vehicle part in the system.
     *
     * @param requestDTO the vehicle part data to create
     * @return the created vehicle part data
     * @throws VehiclePartException if the part name is already registered
     */
    @Transactional
    public VehiclePartResponseDTO create(VehiclePartRequestDTO requestDTO) {
        log.info("Creating vehicle part: {}", requestDTO.getName());

        validateNameUniqueness(requestDTO.getName());

        var vehiclePart = vehiclePartMapper.toEntity(requestDTO);
        var savedVehiclePart = vehiclePartRepository.save(vehiclePart);

        log.info("Vehicle part created successfully. ID: {}", savedVehiclePart.getId());
        return vehiclePartMapper.toResponseDTO(savedVehiclePart);
    }

    /**
     * Finds a vehicle part by its unique identifier.
     *
     * @param id the vehicle part ID
     * @return the vehicle part data
     * @throws ResourceNotFoundException if the vehicle part is not found
     */
    @Transactional(readOnly = true)
    public VehiclePartResponseDTO findById(UUID id) {
        log.info("Finding vehicle part by ID: {}", id);

        var vehiclePart = vehiclePartRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("VehiclePart", "id", id));

        return vehiclePartMapper.toResponseDTO(vehiclePart);
    }

    /**
     * Retrieves all vehicle parts registered in the system.
     *
     * @return list of all vehicle parts
     */
    @Transactional(readOnly = true)
    public List<VehiclePartResponseDTO> findAll() {
        log.info("Finding all vehicle parts");

        return vehiclePartRepository.findAll()
                .stream()
                .map(vehiclePartMapper::toResponseDTO)
                .toList();
    }

    /**
     * Updates an existing vehicle part's information.
     *
     * @param id the vehicle part ID to update
     * @param requestDTO the new vehicle part data
     * @return the updated vehicle part data
     * @throws ResourceNotFoundException if the vehicle part is not found
     * @throws VehiclePartException if the new name is already registered
     */
    @Transactional
    public VehiclePartResponseDTO update(UUID id, VehiclePartRequestDTO requestDTO) {
        log.info("Updating vehicle part ID: {}", id);

        var vehiclePart = vehiclePartRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("VehiclePart", "id", id));

        validateNameUniquenessForUpdate(requestDTO.getName(), id);

        vehiclePartMapper.updateEntityFromDTO(vehiclePart, requestDTO);
        var updatedVehiclePart = vehiclePartRepository.save(vehiclePart);

        log.info("Vehicle part updated successfully. ID: {}", updatedVehiclePart.getId());
        return vehiclePartMapper.toResponseDTO(updatedVehiclePart);
    }

    /**
     * Deletes a vehicle part from the system.
     *
     * @param id the vehicle part ID to delete
     * @throws ResourceNotFoundException if the vehicle part is not found
     */
    @Transactional
    public void delete(UUID id) {
        log.info("Deleting vehicle part ID: {}", id);

        if (!vehiclePartRepository.existsById(id)) {
            throw new ResourceNotFoundException("VehiclePart", "id", id);
        }

        vehiclePartRepository.deleteById(id);
        log.info("Vehicle part deleted successfully. ID: {}", id);
    }

    private void validateNameUniqueness(String name) {
        if (vehiclePartRepository.existsByName(name)) {
            throw new VehiclePartException("Vehicle part name already registered");
        }
    }

    private void validateNameUniquenessForUpdate(String name, UUID vehiclePartId) {
        if (vehiclePartRepository.existsByNameAndIdNot(name, vehiclePartId)) {
            throw new VehiclePartException("Vehicle part name already registered");
        }
    }
}

