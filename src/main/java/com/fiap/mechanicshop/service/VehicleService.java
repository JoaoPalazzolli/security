package com.fiap.mechanicshop.service;

import com.fiap.mechanicshop.domain.model.Customer;
import com.fiap.mechanicshop.dto.request.VehicleRequestDTO;
import com.fiap.mechanicshop.dto.response.VehicleResponseDTO;
import com.fiap.mechanicshop.exception.ResourceNotFoundException;
import com.fiap.mechanicshop.exception.VehicleException;
import com.fiap.mechanicshop.mapper.VehicleMapper;
import com.fiap.mechanicshop.repository.CustomerRepository;
import com.fiap.mechanicshop.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Service for Vehicle operations.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final CustomerRepository customerRepository;
    private final VehicleMapper vehicleMapper;


    /**
     * Creates a new vehicle in the system.
     *
     * @param requestDTO the vehicle data to create
     * @return the created vehicle data
     * @throws VehicleException if the license plate is already registered
     * @throws ResourceNotFoundException if the customer does not exist
     */
    @Transactional
    public VehicleResponseDTO create(VehicleRequestDTO requestDTO) {
        log.info("Creating vehicle for customer: {}", requestDTO.getCustomerId());

        String normalizedPlate = normalizePlate(requestDTO.getPlate());
        requestDTO.setPlate(normalizedPlate);

        validatePlateUniqueness(normalizedPlate);

        var customer = findCustomerById(requestDTO.getCustomerId());

        var vehicle = vehicleMapper.toEntity(requestDTO, customer);
        var savedVehicle = vehicleRepository.save(vehicle);

        log.info("Vehicle created successfully. ID: {}", savedVehicle.getId());
        return vehicleMapper.toResponseDTO(savedVehicle);
    }

    /**
     * Finds a vehicle by its unique identifier.
     *
     * @param id the vehicle ID
     * @return the vehicle data
     * @throws ResourceNotFoundException if the vehicle is not found
     */
    @Transactional(readOnly = true)
    public VehicleResponseDTO findById(UUID id) {
        log.info("Finding vehicle by ID: {}", id);

        var vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", "id", id));

        return vehicleMapper.toResponseDTO(vehicle);
    }

    /**
     * Finds a vehicle by its license plate.
     *
     * @param plate the vehicle license plate
     * @return the vehicle data
     * @throws ResourceNotFoundException if the vehicle is not found
     */
    @Transactional(readOnly = true)
    public VehicleResponseDTO findByPlate(String plate) {
        log.info("Finding vehicle by plate: {}", plate);

        String normalizedPlate = normalizePlate(plate);
        var vehicle = vehicleRepository.findByPlate(normalizedPlate)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", "plate", normalizedPlate));

        return vehicleMapper.toResponseDTO(vehicle);
    }

    /**
     * Retrieves all vehicles registered in the system.
     *
     * @return list of all vehicles
     */
    @Transactional(readOnly = true)
    public List<VehicleResponseDTO> findAll() {
        log.info("Finding all vehicles");

        return vehicleRepository.findAll()
                .stream()
                .map(vehicleMapper::toResponseDTO)
                .toList();
    }

    /**
     * Finds all vehicles belonging to a specific customer.
     *
     * @param customerId the customer ID
     * @return list of vehicles owned by the customer
     */
    @Transactional(readOnly = true)
    public List<VehicleResponseDTO> findByCustomerId(UUID customerId) {
        log.info("Finding vehicles for customer: {}", customerId);

        return vehicleRepository.findAllByCustomerId(customerId)
                .stream()
                .map(vehicleMapper::toResponseDTO)
                .toList();
    }

    /**
     * Updates an existing vehicle's information.
     *
     * @param id the vehicle ID to update
     * @param requestDTO the new vehicle data
     * @return the updated vehicle data
     * @throws ResourceNotFoundException if the vehicle or customer is not found
     * @throws VehicleException if the new license plate is already registered
     */
    @Transactional
    public VehicleResponseDTO update(UUID id, VehicleRequestDTO requestDTO) {
        log.info("Updating vehicle ID: {}", id);

        var vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", "id", id));

        String normalizedPlate = normalizePlate(requestDTO.getPlate());
        requestDTO.setPlate(normalizedPlate);

        validatePlateUniquenessForUpdate(normalizedPlate, id);

        var customer = findCustomerById(requestDTO.getCustomerId());

        vehicleMapper.updateEntityFromDTO(vehicle, requestDTO, customer);
        var updatedVehicle = vehicleRepository.save(vehicle);

        log.info("Vehicle updated successfully. ID: {}", updatedVehicle.getId());
        return vehicleMapper.toResponseDTO(updatedVehicle);
    }

    /**
     * Updates an existing vehicle's information by license plate.
     *
     * @param plate the vehicle license plate to update
     * @param requestDTO the new vehicle data
     * @return the updated vehicle data
     * @throws ResourceNotFoundException if the vehicle or customer is not found
     * @throws VehicleException if the new license plate is already registered
     */
    @Transactional
    public VehicleResponseDTO update(String plate, VehicleRequestDTO requestDTO) {
        log.info("Updating vehicle with plate: {}", plate);

        String normalizedPlate = normalizePlate(plate);
        var vehicle = vehicleRepository.findByPlate(normalizedPlate)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", "plate", normalizedPlate));

        String newNormalizedPlate = normalizePlate(requestDTO.getPlate());
        requestDTO.setPlate(newNormalizedPlate);

        validatePlateUniquenessForUpdate(newNormalizedPlate, vehicle.getId());

        var customer = findCustomerById(requestDTO.getCustomerId());

        vehicleMapper.updateEntityFromDTO(vehicle, requestDTO, customer);
        var updatedVehicle = vehicleRepository.save(vehicle);

        log.info("Vehicle updated successfully. Plate: {}", updatedVehicle.getPlate());
        return vehicleMapper.toResponseDTO(updatedVehicle);
    }

    /**
     * Deletes a vehicle from the system.
     *
     * @param id the vehicle ID to delete
     * @throws ResourceNotFoundException if the vehicle is not found
     */
    @Transactional
    public void delete(UUID id) {
        log.info("Deleting vehicle ID: {}", id);

        if (!vehicleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicle", "id", id);
        }

        vehicleRepository.deleteById(id);
        log.info("Vehicle deleted successfully. ID: {}", id);
    }

    /**
     * Deletes a vehicle from the system by license plate.
     *
     * @param plate the vehicle license plate to delete
     * @throws ResourceNotFoundException if the vehicle is not found
     */
    @Transactional
    public void delete(String plate) {
        log.info("Deleting vehicle with plate: {}", plate);

        String normalizedPlate = normalizePlate(plate);
        var vehicle = vehicleRepository.findByPlate(normalizedPlate)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", "plate", normalizedPlate));

        vehicleRepository.delete(vehicle);
        log.info("Vehicle deleted successfully. Plate: {}", normalizedPlate);
    }

    /**
     * Normalizes the license plate by converting to uppercase and removing special characters.
     *
     * @param plate the raw plate string
     * @return the normalized plate
     */
    private String normalizePlate(String plate) {
        if (plate == null) {
            return null;
        }
        return plate.toUpperCase()
                .replace("-", "")
                .replace(" ", "")
                .trim();
    }

    private void validatePlateUniqueness(String plate) {
        if (vehicleRepository.existsByPlate(plate)) {
            throw new VehicleException("Placa já cadastrada no sistema");
        }
    }

    private void validatePlateUniquenessForUpdate(String plate, UUID vehicleId) {
        if (vehicleRepository.existsByPlateAndIdNot(plate, vehicleId)) {
            throw new VehicleException("Placa já cadastrada no sistema");
        }
    }

    private Customer findCustomerById(UUID customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", customerId));
    }
}
