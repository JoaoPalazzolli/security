package com.fiap.mechanicshop.service;

import com.fiap.mechanicshop.domain.model.Customer;
import com.fiap.mechanicshop.domain.model.Vehicle;
import com.fiap.mechanicshop.dto.request.VehicleRequestDTO;
import com.fiap.mechanicshop.dto.response.VehicleResponseDTO;
import com.fiap.mechanicshop.exception.ResourceNotFoundException;
import com.fiap.mechanicshop.exception.VehicleException;
import com.fiap.mechanicshop.mapper.VehicleMapper;
import com.fiap.mechanicshop.repository.CustomerRepository;
import com.fiap.mechanicshop.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for VehicleService.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("VehicleService Tests")
class VehicleServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private VehicleMapper vehicleMapper;

    @InjectMocks
    private VehicleService vehicleService;

    private UUID customerId;
    private UUID vehicleId;
    private Customer customer;
    private Vehicle vehicle;
    private VehicleRequestDTO requestDTO;
    private VehicleResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        customerId = UUID.randomUUID();
        vehicleId = UUID.randomUUID();

        customer = Customer.builder()
                .id(customerId)
                .name("John Doe")
                .cpfCnpj("12345678900")
                .phone("11999999999")
                .build();

        vehicle = Vehicle.builder()
                .id(vehicleId)
                .customer(customer)
                .plate("ABC1234")
                .brand("Toyota")
                .model("Corolla")
                .year((short) 2023)
                .createdAt(OffsetDateTime.now())
                .build();

        requestDTO = VehicleRequestDTO.builder()
                .customerId(customerId)
                .plate("ABC1234")
                .brand("Toyota")
                .model("Corolla")
                .year((short) 2023)
                .build();

        responseDTO = VehicleResponseDTO.builder()
                .id(vehicleId)
                .customerId(customerId)
                .plate("ABC1234")
                .brand("Toyota")
                .model("Corolla")
                .year((short) 2023)
                .createdAt(OffsetDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Should create vehicle successfully")
    void shouldCreateVehicleSuccessfully() {
        // Arrange
        when(vehicleRepository.existsByPlate(anyString())).thenReturn(false);
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(vehicleMapper.toEntity(requestDTO, customer)).thenReturn(vehicle);
        when(vehicleRepository.save(any(Vehicle.class))).thenReturn(vehicle);
        when(vehicleMapper.toResponseDTO(vehicle)).thenReturn(responseDTO);

        // Act
        VehicleResponseDTO result = vehicleService.create(requestDTO);

        // Assert
        assertNotNull(result);
        assertEquals(responseDTO.getId(), result.getId());
        assertEquals(responseDTO.getPlate(), result.getPlate());
        verify(vehicleRepository).existsByPlate("ABC1234");
        verify(customerRepository).findById(customerId);
        verify(vehicleRepository).save(any(Vehicle.class));
    }

    @Test
    @DisplayName("Should throw VehicleException when plate already exists")
    void shouldThrowVehicleExceptionWhenPlateExists() {
        // Arrange
        when(vehicleRepository.existsByPlate(anyString())).thenReturn(true);

        // Act & Assert
        VehicleException exception = assertThrows(VehicleException.class,
                () -> vehicleService.create(requestDTO));

        assertEquals("Placa já cadastrada no sistema", exception.getMessage());
        verify(vehicleRepository).existsByPlate("ABC1234");
        verify(vehicleRepository, never()).save(any(Vehicle.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when customer not found")
    void shouldThrowResourceNotFoundExceptionWhenCustomerNotFound() {
        // Arrange
        when(vehicleRepository.existsByPlate(anyString())).thenReturn(false);
        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> vehicleService.create(requestDTO));

        assertTrue(exception.getMessage().contains("Customer"));
        verify(customerRepository).findById(customerId);
        verify(vehicleRepository, never()).save(any(Vehicle.class));
    }

    @Test
    @DisplayName("Should find vehicle by ID successfully")
    void shouldFindVehicleByIdSuccessfully() {
        // Arrange
        when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.of(vehicle));
        when(vehicleMapper.toResponseDTO(vehicle)).thenReturn(responseDTO);

        // Act
        VehicleResponseDTO result = vehicleService.findById(vehicleId);

        // Assert
        assertNotNull(result);
        assertEquals(vehicleId, result.getId());
        verify(vehicleRepository).findById(vehicleId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when vehicle not found by ID")
    void shouldThrowResourceNotFoundExceptionWhenVehicleNotFoundById() {
        // Arrange
        when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> vehicleService.findById(vehicleId));

        assertTrue(exception.getMessage().contains("Vehicle"));
        verify(vehicleRepository).findById(vehicleId);
    }

    @Test
    @DisplayName("Should find all vehicles successfully")
    void shouldFindAllVehiclesSuccessfully() {
        // Arrange
        List<Vehicle> vehicles = Arrays.asList(vehicle);
        when(vehicleRepository.findAll()).thenReturn(vehicles);
        when(vehicleMapper.toResponseDTO(vehicle)).thenReturn(responseDTO);

        // Act
        List<VehicleResponseDTO> result = vehicleService.findAll();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(vehicleRepository).findAll();
    }

    @Test
    @DisplayName("Should find vehicles by customer ID successfully")
    void shouldFindVehiclesByCustomerIdSuccessfully() {
        // Arrange
        List<Vehicle> vehicles = Arrays.asList(vehicle);
        when(vehicleRepository.findAllByCustomerId(customerId)).thenReturn(vehicles);
        when(vehicleMapper.toResponseDTO(vehicle)).thenReturn(responseDTO);

        // Act
        List<VehicleResponseDTO> result = vehicleService.findByCustomerId(customerId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(vehicleRepository).findAllByCustomerId(customerId);
    }

    @Test
    @DisplayName("Given valid update data, When updating vehicle, Then should return updated vehicle")
    void givenValidUpdateData_whenUpdatingVehicle_thenShouldReturnUpdatedVehicle() {
        // Arrange
        when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.of(vehicle));
        when(vehicleRepository.existsByPlateAndIdNot(anyString(), eq(vehicleId))).thenReturn(false);
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(vehicleRepository.save(any(Vehicle.class))).thenReturn(vehicle);
        when(vehicleMapper.toResponseDTO(vehicle)).thenReturn(responseDTO);
        doNothing().when(vehicleMapper).updateEntityFromDTO(vehicle, requestDTO, customer);

        // Act
        VehicleResponseDTO result = vehicleService.update(vehicleId, requestDTO);

        // Assert
        assertNotNull(result);
        assertEquals(vehicleId, result.getId());
        verify(vehicleRepository).findById(vehicleId);
        verify(vehicleRepository).existsByPlateAndIdNot("ABC1234", vehicleId);
        verify(vehicleRepository).save(vehicle);
    }

    @Test
    @DisplayName("Given non-existent vehicle ID, When updating, Then should throw ResourceNotFoundException")
    void givenNonExistentVehicleId_whenUpdating_thenShouldThrowResourceNotFoundException() {
        // Arrange
        when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> vehicleService.update(vehicleId, requestDTO));

        assertTrue(exception.getMessage().contains("Vehicle"));
        verify(vehicleRepository).findById(vehicleId);
        verify(vehicleRepository, never()).save(any(Vehicle.class));
    }

    @Test
    @DisplayName("Given duplicate plate on update, When updating vehicle, Then should throw VehicleException")
    void givenDuplicatePlateOnUpdate_whenUpdatingVehicle_thenShouldThrowVehicleException() {
        // Arrange
        when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.of(vehicle));
        when(vehicleRepository.existsByPlateAndIdNot(anyString(), eq(vehicleId))).thenReturn(true);

        // Act & Assert
        VehicleException exception = assertThrows(VehicleException.class,
                () -> vehicleService.update(vehicleId, requestDTO));

        assertEquals("Placa já cadastrada no sistema", exception.getMessage());
        verify(vehicleRepository).findById(vehicleId);
        verify(vehicleRepository, never()).save(any(Vehicle.class));
    }

    @Test
    @DisplayName("Given existing vehicle ID, When deleting, Then should delete successfully")
    void givenExistingVehicleId_whenDeleting_thenShouldDeleteSuccessfully() {
        // Arrange
        when(vehicleRepository.existsById(vehicleId)).thenReturn(true);
        doNothing().when(vehicleRepository).deleteById(vehicleId);

        // Act
        vehicleService.delete(vehicleId);

        // Assert
        verify(vehicleRepository).existsById(vehicleId);
        verify(vehicleRepository).deleteById(vehicleId);
    }

    @Test
    @DisplayName("Given non-existent vehicle ID, When deleting, Then should throw ResourceNotFoundException")
    void givenNonExistentVehicleId_whenDeleting_thenShouldThrowResourceNotFoundException() {
        // Arrange
        when(vehicleRepository.existsById(vehicleId)).thenReturn(false);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> vehicleService.delete(vehicleId));

        assertTrue(exception.getMessage().contains("Vehicle"));
        verify(vehicleRepository).existsById(vehicleId);
        verify(vehicleRepository, never()).deleteById(any());
    }

    // ========== TESTES DE NORMALIZAÇÃO DE PLACA ==========

    @Test
    @DisplayName("Given lowercase plate, When creating vehicle, Then should normalize to uppercase")
    void givenLowercasePlate_whenCreatingVehicle_thenShouldNormalizeToUppercase() {
        // Arrange
        requestDTO.setPlate("abc1234");
        when(vehicleRepository.existsByPlate("ABC1234")).thenReturn(false);
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(vehicleMapper.toEntity(any(VehicleRequestDTO.class), eq(customer))).thenReturn(vehicle);
        when(vehicleRepository.save(any(Vehicle.class))).thenReturn(vehicle);
        when(vehicleMapper.toResponseDTO(vehicle)).thenReturn(responseDTO);

        // Act
        VehicleResponseDTO result = vehicleService.create(requestDTO);

        // Assert
        assertNotNull(result);
        assertEquals("ABC1234", requestDTO.getPlate());
        verify(vehicleRepository).existsByPlate("ABC1234");
    }

    @Test
    @DisplayName("Given plate with hyphen, When creating vehicle, Then should remove hyphen")
    void givenPlateWithHyphen_whenCreatingVehicle_thenShouldRemoveHyphen() {
        // Arrange
        requestDTO.setPlate("ABC-1234");
        when(vehicleRepository.existsByPlate("ABC1234")).thenReturn(false);
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(vehicleMapper.toEntity(any(VehicleRequestDTO.class), eq(customer))).thenReturn(vehicle);
        when(vehicleRepository.save(any(Vehicle.class))).thenReturn(vehicle);
        when(vehicleMapper.toResponseDTO(vehicle)).thenReturn(responseDTO);

        // Act
        VehicleResponseDTO result = vehicleService.create(requestDTO);

        // Assert
        assertNotNull(result);
        assertEquals("ABC1234", requestDTO.getPlate());
        verify(vehicleRepository).existsByPlate("ABC1234");
    }

    @Test
    @DisplayName("Given plate with spaces, When creating vehicle, Then should remove spaces")
    void givenPlateWithSpaces_whenCreatingVehicle_thenShouldRemoveSpaces() {
        // Arrange
        requestDTO.setPlate(" ABC 1234 ");
        when(vehicleRepository.existsByPlate("ABC1234")).thenReturn(false);
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(vehicleMapper.toEntity(any(VehicleRequestDTO.class), eq(customer))).thenReturn(vehicle);
        when(vehicleRepository.save(any(Vehicle.class))).thenReturn(vehicle);
        when(vehicleMapper.toResponseDTO(vehicle)).thenReturn(responseDTO);

        // Act
        VehicleResponseDTO result = vehicleService.create(requestDTO);

        // Assert
        assertNotNull(result);
        assertEquals("ABC1234", requestDTO.getPlate());
        verify(vehicleRepository).existsByPlate("ABC1234");
    }

    @Test
    @DisplayName("Given Mercosul plate format, When creating vehicle, Then should normalize correctly")
    void givenMercoSulPlateFormat_whenCreatingVehicle_thenShouldNormalizeCorrectly() {
        // Arrange
        requestDTO.setPlate("abc1d23");
        vehicle.setPlate("ABC1D23");
        responseDTO.setPlate("ABC1D23");

        when(vehicleRepository.existsByPlate("ABC1D23")).thenReturn(false);
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(vehicleMapper.toEntity(any(VehicleRequestDTO.class), eq(customer))).thenReturn(vehicle);
        when(vehicleRepository.save(any(Vehicle.class))).thenReturn(vehicle);
        when(vehicleMapper.toResponseDTO(vehicle)).thenReturn(responseDTO);

        // Act
        VehicleResponseDTO result = vehicleService.create(requestDTO);

        // Assert
        assertNotNull(result);
        assertEquals("ABC1D23", requestDTO.getPlate());
        verify(vehicleRepository).existsByPlate("ABC1D23");
    }

    @Test
    @DisplayName("Given plate needing normalization on update, When updating vehicle, Then should normalize plate")
    void givenPlateNeedingNormalizationOnUpdate_whenUpdatingVehicle_thenShouldNormalizePlate() {
        // Arrange
        requestDTO.setPlate("xyz-9876");
        when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.of(vehicle));
        when(vehicleRepository.existsByPlateAndIdNot("XYZ9876", vehicleId)).thenReturn(false);
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(vehicleRepository.save(any(Vehicle.class))).thenReturn(vehicle);
        when(vehicleMapper.toResponseDTO(vehicle)).thenReturn(responseDTO);
        doNothing().when(vehicleMapper).updateEntityFromDTO(eq(vehicle), any(VehicleRequestDTO.class), eq(customer));

        // Act
        VehicleResponseDTO result = vehicleService.update(vehicleId, requestDTO);

        // Assert
        assertNotNull(result);
        assertEquals("XYZ9876", requestDTO.getPlate());
        verify(vehicleRepository).existsByPlateAndIdNot("XYZ9876", vehicleId);
    }

    @Test
    @DisplayName("Given duplicate plate after normalization, When creating vehicle, Then should detect duplicate")
    void givenDuplicatePlateAfterNormalization_whenCreatingVehicle_thenShouldDetectDuplicate() {
        // Arrange
        requestDTO.setPlate("abc-1234");
        when(vehicleRepository.existsByPlate("ABC1234")).thenReturn(true);

        // Act & Assert
        VehicleException exception = assertThrows(VehicleException.class,
                () -> vehicleService.create(requestDTO));

        assertEquals("Placa já cadastrada no sistema", exception.getMessage());
        verify(vehicleRepository).existsByPlate("ABC1234");
        verify(vehicleRepository, never()).save(any(Vehicle.class));
    }

    @Test
    @DisplayName("Given duplicate plate after normalization on update, When updating vehicle, Then should detect duplicate")
    void givenDuplicatePlateAfterNormalizationOnUpdate_whenUpdatingVehicle_thenShouldDetectDuplicate() {
        // Arrange
        requestDTO.setPlate("xyz-9876");
        when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.of(vehicle));
        when(vehicleRepository.existsByPlateAndIdNot("XYZ9876", vehicleId)).thenReturn(true);

        // Act & Assert
        VehicleException exception = assertThrows(VehicleException.class,
                () -> vehicleService.update(vehicleId, requestDTO));

        assertEquals("Placa já cadastrada no sistema", exception.getMessage());
        verify(vehicleRepository).existsByPlateAndIdNot("XYZ9876", vehicleId);
        verify(vehicleRepository, never()).save(any(Vehicle.class));
    }
}

