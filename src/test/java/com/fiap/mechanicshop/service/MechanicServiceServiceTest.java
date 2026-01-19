package com.fiap.mechanicshop.service;

import com.fiap.mechanicshop.domain.model.Service;
import com.fiap.mechanicshop.dto.request.ServiceRequestDTO;
import com.fiap.mechanicshop.dto.response.ServiceResponseDTO;
import com.fiap.mechanicshop.exception.ResourceNotFoundException;
import com.fiap.mechanicshop.exception.ServiceException;
import com.fiap.mechanicshop.mapper.ServiceMapper;
import com.fiap.mechanicshop.repository.ServiceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for MechanicService.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MechanicService Tests")
class MechanicServiceServiceTest {

    @Mock
    private ServiceRepository serviceRepository;

    @Mock
    private ServiceMapper serviceMapper;

    @InjectMocks
    private MechanicServiceService mechanicService;

    private UUID serviceId;
    private Service service;
    private ServiceRequestDTO requestDTO;
    private ServiceResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        serviceId = UUID.randomUUID();

        service = Service.builder()
                .id(serviceId)
                .name("Troca de Óleo")
                .baseValue(BigDecimal.valueOf(150.00))
                .build();

        requestDTO = ServiceRequestDTO.builder()
                .name("Troca de Óleo")
                .baseValue(BigDecimal.valueOf(150.00))
                .build();

        responseDTO = ServiceResponseDTO.builder()
                .id(serviceId)
                .name("Troca de Óleo")
                .baseValue(BigDecimal.valueOf(150.00))
                .build();
    }

    @Test
    @DisplayName("Should create service successfully")
    void shouldCreateServiceSuccessfully() {
        // Arrange
        when(serviceRepository.existsByNameIgnoreCase(anyString())).thenReturn(false);
        when(serviceMapper.toEntity(any(ServiceRequestDTO.class))).thenReturn(service);
        when(serviceRepository.save(any(Service.class))).thenReturn(service);
        when(serviceMapper.toResponseDTO(any(Service.class))).thenReturn(responseDTO);

        // Act
        ServiceResponseDTO result = mechanicService.create(requestDTO);

        // Assert
        assertNotNull(result);
        assertEquals("Troca de Óleo", result.getName());
        assertEquals(BigDecimal.valueOf(150.00), result.getBaseValue());
        verify(serviceRepository, times(1)).existsByNameIgnoreCase("Troca de Óleo");
        verify(serviceRepository, times(1)).save(any(Service.class));
    }

    @Test
    @DisplayName("Should throw ServiceException when name already exists")
    void shouldThrowExceptionWhenNameAlreadyExists() {
        // Arrange
        when(serviceRepository.existsByNameIgnoreCase(anyString())).thenReturn(true);

        // Act & Assert
        ServiceException exception = assertThrows(
                ServiceException.class,
                () -> mechanicService.create(requestDTO)
        );

        assertEquals("Nome do serviço já cadastrado", exception.getMessage());
        verify(serviceRepository, times(1)).existsByNameIgnoreCase("Troca de Óleo");
        verify(serviceRepository, never()).save(any(Service.class));
    }

    @Test
    @DisplayName("Should find service by id successfully")
    void shouldFindServiceByIdSuccessfully() {
        // Arrange
        when(serviceRepository.findById(any(UUID.class))).thenReturn(Optional.of(service));
        when(serviceMapper.toResponseDTO(any(Service.class))).thenReturn(responseDTO);

        // Act
        ServiceResponseDTO result = mechanicService.findById(serviceId);

        // Assert
        assertNotNull(result);
        assertEquals(serviceId, result.getId());
        assertEquals("Troca de Óleo", result.getName());
        verify(serviceRepository, times(1)).findById(serviceId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when service not found")
    void shouldThrowExceptionWhenServiceNotFound() {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();
        when(serviceRepository.findById(any(UUID.class))).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> mechanicService.findById(nonExistentId)
        );

        assertTrue(exception.getMessage().contains("Service"));
        verify(serviceRepository, times(1)).findById(nonExistentId);
    }

    @Test
    @DisplayName("Should find all services successfully")
    void shouldFindAllServicesSuccessfully() {
        // Arrange
        Service service2 = Service.builder()
                .id(UUID.randomUUID())
                .name("Alinhamento")
                .baseValue(BigDecimal.valueOf(80.00))
                .build();

        ServiceResponseDTO responseDTO2 = ServiceResponseDTO.builder()
                .id(service2.getId())
                .name("Alinhamento")
                .baseValue(BigDecimal.valueOf(80.00))
                .build();

        when(serviceRepository.findAll()).thenReturn(List.of(service, service2));
        when(serviceMapper.toResponseDTO(service)).thenReturn(responseDTO);
        when(serviceMapper.toResponseDTO(service2)).thenReturn(responseDTO2);

        // Act
        List<ServiceResponseDTO> result = mechanicService.findAll();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Troca de Óleo", result.get(0).getName());
        assertEquals("Alinhamento", result.get(1).getName());
        verify(serviceRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return empty list when no services exist")
    void shouldReturnEmptyListWhenNoServicesExist() {
        // Arrange
        when(serviceRepository.findAll()).thenReturn(List.of());

        // Act
        List<ServiceResponseDTO> result = mechanicService.findAll();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(serviceRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should update service successfully")
    void shouldUpdateServiceSuccessfully() {
        // Arrange
        ServiceRequestDTO updateRequestDTO = ServiceRequestDTO.builder()
                .name("Troca de Óleo Completa")
                .baseValue(BigDecimal.valueOf(180.00))
                .build();

        ServiceResponseDTO updatedResponseDTO = ServiceResponseDTO.builder()
                .id(serviceId)
                .name("Troca de Óleo Completa")
                .baseValue(BigDecimal.valueOf(180.00))
                .build();

        when(serviceRepository.findById(any(UUID.class))).thenReturn(Optional.of(service));
        when(serviceRepository.existsByNameAndIdNot(anyString(), any(UUID.class))).thenReturn(false);
        doNothing().when(serviceMapper).updateEntityFromDTO(any(Service.class), any(ServiceRequestDTO.class));
        when(serviceRepository.save(any(Service.class))).thenReturn(service);
        when(serviceMapper.toResponseDTO(any(Service.class))).thenReturn(updatedResponseDTO);

        // Act
        ServiceResponseDTO result = mechanicService.update(serviceId, updateRequestDTO);

        // Assert
        assertNotNull(result);
        assertEquals("Troca de Óleo Completa", result.getName());
        assertEquals(BigDecimal.valueOf(180.00), result.getBaseValue());
        verify(serviceRepository, times(1)).findById(serviceId);
        verify(serviceRepository, times(1)).save(any(Service.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when updating non-existing service")
    void shouldThrowExceptionWhenUpdatingNonExistingService() {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();
        when(serviceRepository.findById(any(UUID.class))).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> mechanicService.update(nonExistentId, requestDTO)
        );

        assertTrue(exception.getMessage().contains("Service"));
        verify(serviceRepository, times(1)).findById(nonExistentId);
        verify(serviceRepository, never()).save(any(Service.class));
    }

    @Test
    @DisplayName("Should throw ServiceException when updating with duplicate name")
    void shouldThrowExceptionWhenUpdatingWithDuplicateName() {
        // Arrange
        ServiceRequestDTO updateRequestDTO = ServiceRequestDTO.builder()
                .name("Nome Duplicado")
                .baseValue(BigDecimal.valueOf(180.00))
                .build();

        when(serviceRepository.findById(any(UUID.class))).thenReturn(Optional.of(service));
        when(serviceRepository.existsByNameAndIdNot(anyString(), any(UUID.class))).thenReturn(true);

        // Act & Assert
        ServiceException exception = assertThrows(
                ServiceException.class,
                () -> mechanicService.update(serviceId, updateRequestDTO)
        );

        assertEquals("Nome do serviço já cadastrado", exception.getMessage());
        verify(serviceRepository, times(1)).findById(serviceId);
        verify(serviceRepository, times(1)).existsByNameAndIdNot("Nome Duplicado", serviceId);
        verify(serviceRepository, never()).save(any(Service.class));
    }

    @Test
    @DisplayName("Should delete service successfully")
    void shouldDeleteServiceSuccessfully() {
        // Arrange
        when(serviceRepository.existsById(any(UUID.class))).thenReturn(true);
        doNothing().when(serviceRepository).deleteById(any(UUID.class));

        // Act & Assert
        assertDoesNotThrow(() -> mechanicService.delete(serviceId));
        verify(serviceRepository, times(1)).existsById(serviceId);
        verify(serviceRepository, times(1)).deleteById(serviceId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deleting non-existing service")
    void shouldThrowExceptionWhenDeletingNonExistingService() {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();
        when(serviceRepository.existsById(any(UUID.class))).thenReturn(false);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> mechanicService.delete(nonExistentId)
        );

        assertTrue(exception.getMessage().contains("Service"));
        verify(serviceRepository, times(1)).existsById(nonExistentId);
        verify(serviceRepository, never()).deleteById(any(UUID.class));
    }

    @Test
    @DisplayName("Should find services by name using LIKE case-insensitive")
    void shouldFindServicesByNameUsingLikeCaseInsensitive() {
        // Arrange
        Service anotherService = Service.builder()
                .id(UUID.randomUUID())
                .name("troca de óleo parcial")
                .baseValue(BigDecimal.valueOf(120.00))
                .build();

        ServiceResponseDTO anotherResponse = ServiceResponseDTO.builder()
                .id(anotherService.getId())
                .name("troca de óleo parcial")
                .baseValue(BigDecimal.valueOf(120.00))
                .build();

        when(serviceRepository.findByNameContainingIgnoreCase("troca"))
                .thenReturn(List.of(service, anotherService));
        when(serviceMapper.toResponseDTO(service)).thenReturn(responseDTO);
        when(serviceMapper.toResponseDTO(anotherService)).thenReturn(anotherResponse);

        // Act
        List<ServiceResponseDTO> result = mechanicService.findByName("troca");

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Troca de Óleo", result.get(0).getName());
        assertEquals("troca de óleo parcial", result.get(1).getName());
        verify(serviceRepository, times(1)).findByNameContainingIgnoreCase("troca");
    }
}
