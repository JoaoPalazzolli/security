package com.fiap.mechanicshop.service;

import com.fiap.mechanicshop.domain.model.VehiclePart;
import com.fiap.mechanicshop.dto.request.VehiclePartRequestDTO;
import com.fiap.mechanicshop.dto.response.VehiclePartResponseDTO;
import com.fiap.mechanicshop.exception.ResourceNotFoundException;
import com.fiap.mechanicshop.exception.VehiclePartException;
import com.fiap.mechanicshop.mapper.VehiclePartMapper;
import com.fiap.mechanicshop.repository.VehiclePartRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for VehiclePartService.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("VehiclePartService Tests")
class VehiclePartServiceTest {

    @Mock
    private VehiclePartRepository vehiclePartRepository;

    @Mock
    private VehiclePartMapper vehiclePartMapper;

    @InjectMocks
    private VehiclePartService vehiclePartService;

    private UUID vehiclePartId;
    private VehiclePart vehiclePart;
    private VehiclePartRequestDTO requestDTO;
    private VehiclePartResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        vehiclePartId = UUID.randomUUID();

        vehiclePart = VehiclePart.builder()
                .id(vehiclePartId)
                .name("Filtro de Óleo")
                .stockQuantity(10)
                .baseValue(BigDecimal.valueOf(45.50))
                .build();

        requestDTO = VehiclePartRequestDTO.builder()
                .name("Filtro de Óleo")
                .stockQuantity(10)
                .baseValue(BigDecimal.valueOf(45.50))
                .build();

        responseDTO = VehiclePartResponseDTO.builder()
                .id(vehiclePartId)
                .name("Filtro de Óleo")
                .stockQuantity(10)
                .baseValue(BigDecimal.valueOf(45.50))
                .build();
    }

    @Test
    @DisplayName("Should create vehicle part successfully")
    void shouldCreateVehiclePartSuccessfully() {
        // Arrange
        when(vehiclePartRepository.existsByName(anyString())).thenReturn(false);
        when(vehiclePartMapper.toEntity(any(VehiclePartRequestDTO.class))).thenReturn(vehiclePart);
        when(vehiclePartRepository.save(any(VehiclePart.class))).thenReturn(vehiclePart);
        when(vehiclePartMapper.toResponseDTO(any(VehiclePart.class))).thenReturn(responseDTO);

        // Act
        VehiclePartResponseDTO result = vehiclePartService.create(requestDTO);

        // Assert
        assertNotNull(result);
        assertEquals("Filtro de Óleo", result.getName());
        assertEquals(BigDecimal.valueOf(45.50), result.getBaseValue());
        assertEquals(10, result.getStockQuantity());
        verify(vehiclePartRepository, times(1)).existsByName("Filtro de Óleo");
        verify(vehiclePartRepository, times(1)).save(any(VehiclePart.class));
    }

    @Test
    @DisplayName("Should throw VehiclePartException when name already exists")
    void shouldThrowExceptionWhenNameAlreadyExists() {
        // Arrange
        when(vehiclePartRepository.existsByName(anyString())).thenReturn(true);

        // Act & Assert
        VehiclePartException exception = assertThrows(
                VehiclePartException.class,
                () -> vehiclePartService.create(requestDTO)
        );

        assertEquals("Vehicle part name already registered", exception.getMessage());
        verify(vehiclePartRepository, times(1)).existsByName("Filtro de Óleo");
        verify(vehiclePartRepository, never()).save(any(VehiclePart.class));
    }

    @Test
    @DisplayName("Should find vehicle part by id successfully")
    void shouldFindVehiclePartByIdSuccessfully() {
        // Arrange
        when(vehiclePartRepository.findById(any(UUID.class))).thenReturn(Optional.of(vehiclePart));
        when(vehiclePartMapper.toResponseDTO(any(VehiclePart.class))).thenReturn(responseDTO);

        // Act
        VehiclePartResponseDTO result = vehiclePartService.findById(vehiclePartId);

        // Assert
        assertNotNull(result);
        assertEquals(vehiclePartId, result.getId());
        assertEquals("Filtro de Óleo", result.getName());
        verify(vehiclePartRepository, times(1)).findById(vehiclePartId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when vehicle part not found")
    void shouldThrowExceptionWhenVehiclePartNotFound() {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();
        when(vehiclePartRepository.findById(any(UUID.class))).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> vehiclePartService.findById(nonExistentId)
        );

        assertTrue(exception.getMessage().contains("VehiclePart"));
        verify(vehiclePartRepository, times(1)).findById(nonExistentId);
    }

    @Test
    @DisplayName("Should find all vehicle parts successfully")
    void shouldFindAllVehiclePartsSuccessfully() {
        // Arrange
        VehiclePart vehiclePart2 = VehiclePart.builder()
                .id(UUID.randomUUID())
                .name("Pastilha de Freio")
                .stockQuantity(20)
                .baseValue(BigDecimal.valueOf(85.00))
                .build();

        VehiclePartResponseDTO responseDTO2 = VehiclePartResponseDTO.builder()
                .id(vehiclePart2.getId())
                .name("Pastilha de Freio")
                .stockQuantity(20)
                .baseValue(BigDecimal.valueOf(85.00))
                .build();

        when(vehiclePartRepository.findAll()).thenReturn(Arrays.asList(vehiclePart, vehiclePart2));
        when(vehiclePartMapper.toResponseDTO(vehiclePart)).thenReturn(responseDTO);
        when(vehiclePartMapper.toResponseDTO(vehiclePart2)).thenReturn(responseDTO2);

        // Act
        List<VehiclePartResponseDTO> result = vehiclePartService.findAll();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Filtro de Óleo", result.get(0).getName());
        assertEquals("Pastilha de Freio", result.get(1).getName());
        verify(vehiclePartRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return empty list when no vehicle parts exist")
    void shouldReturnEmptyListWhenNoVehiclePartsExist() {
        // Arrange
        when(vehiclePartRepository.findAll()).thenReturn(List.of());

        // Act
        List<VehiclePartResponseDTO> result = vehiclePartService.findAll();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(vehiclePartRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should update vehicle part successfully")
    void shouldUpdateVehiclePartSuccessfully() {
        // Arrange
        VehiclePartRequestDTO updateRequestDTO = VehiclePartRequestDTO.builder()
                .name("Filtro de Óleo Atualizado")
                .stockQuantity(15)
                .baseValue(BigDecimal.valueOf(50.00))
                .build();

        VehiclePartResponseDTO updatedResponseDTO = VehiclePartResponseDTO.builder()
                .id(vehiclePartId)
                .name("Filtro de Óleo Atualizado")
                .stockQuantity(15)
                .baseValue(BigDecimal.valueOf(50.00))
                .build();

        when(vehiclePartRepository.findById(any(UUID.class))).thenReturn(Optional.of(vehiclePart));
        when(vehiclePartRepository.existsByNameAndIdNot(anyString(), any(UUID.class))).thenReturn(false);
        doNothing().when(vehiclePartMapper).updateEntityFromDTO(any(VehiclePart.class), any(VehiclePartRequestDTO.class));
        when(vehiclePartRepository.save(any(VehiclePart.class))).thenReturn(vehiclePart);
        when(vehiclePartMapper.toResponseDTO(any(VehiclePart.class))).thenReturn(updatedResponseDTO);

        // Act
        VehiclePartResponseDTO result = vehiclePartService.update(vehiclePartId, updateRequestDTO);

        // Assert
        assertNotNull(result);
        assertEquals("Filtro de Óleo Atualizado", result.getName());
        assertEquals(15, result.getStockQuantity());
        assertEquals(BigDecimal.valueOf(50.00), result.getBaseValue());
        verify(vehiclePartRepository, times(1)).findById(vehiclePartId);
        verify(vehiclePartRepository, times(1)).save(any(VehiclePart.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when updating non-existing vehicle part")
    void shouldThrowExceptionWhenUpdatingNonExistingVehiclePart() {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();
        when(vehiclePartRepository.findById(any(UUID.class))).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> vehiclePartService.update(nonExistentId, requestDTO)
        );

        assertTrue(exception.getMessage().contains("VehiclePart"));
        verify(vehiclePartRepository, times(1)).findById(nonExistentId);
        verify(vehiclePartRepository, never()).save(any(VehiclePart.class));
    }

    @Test
    @DisplayName("Should throw VehiclePartException when updating with duplicate name")
    void shouldThrowExceptionWhenUpdatingWithDuplicateName() {
        // Arrange
        VehiclePartRequestDTO updateRequestDTO = VehiclePartRequestDTO.builder()
                .name("Nome Duplicado")
                .stockQuantity(15)
                .baseValue(BigDecimal.valueOf(50.00))
                .build();

        when(vehiclePartRepository.findById(any(UUID.class))).thenReturn(Optional.of(vehiclePart));
        when(vehiclePartRepository.existsByNameAndIdNot(anyString(), any(UUID.class))).thenReturn(true);

        // Act & Assert
        VehiclePartException exception = assertThrows(
                VehiclePartException.class,
                () -> vehiclePartService.update(vehiclePartId, updateRequestDTO)
        );

        assertEquals("Vehicle part name already registered", exception.getMessage());
        verify(vehiclePartRepository, times(1)).findById(vehiclePartId);
        verify(vehiclePartRepository, times(1)).existsByNameAndIdNot("Nome Duplicado", vehiclePartId);
        verify(vehiclePartRepository, never()).save(any(VehiclePart.class));
    }

    @Test
    @DisplayName("Should delete vehicle part successfully")
    void shouldDeleteVehiclePartSuccessfully() {
        // Arrange
        when(vehiclePartRepository.existsById(any(UUID.class))).thenReturn(true);
        doNothing().when(vehiclePartRepository).deleteById(any(UUID.class));

        // Act & Assert
        assertDoesNotThrow(() -> vehiclePartService.delete(vehiclePartId));
        verify(vehiclePartRepository, times(1)).existsById(vehiclePartId);
        verify(vehiclePartRepository, times(1)).deleteById(vehiclePartId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deleting non-existing vehicle part")
    void shouldThrowExceptionWhenDeletingNonExistingVehiclePart() {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();
        when(vehiclePartRepository.existsById(any(UUID.class))).thenReturn(false);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> vehiclePartService.delete(nonExistentId)
        );

        assertTrue(exception.getMessage().contains("VehiclePart"));
        verify(vehiclePartRepository, times(1)).existsById(nonExistentId);
        verify(vehiclePartRepository, never()).deleteById(any(UUID.class));
    }
}

