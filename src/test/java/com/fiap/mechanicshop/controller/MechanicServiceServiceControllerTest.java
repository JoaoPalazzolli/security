package com.fiap.mechanicshop.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fiap.mechanicshop.dto.request.ServiceRequestDTO;
import com.fiap.mechanicshop.dto.response.ServiceResponseDTO;
import com.fiap.mechanicshop.exception.GlobalExceptionHandler;
import com.fiap.mechanicshop.exception.ResourceNotFoundException;
import com.fiap.mechanicshop.exception.ServiceException;
import com.fiap.mechanicshop.service.MechanicServiceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for ServiceController.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ServiceController Tests")
class MechanicServiceServiceControllerTest {

    private MockMvc mockMvc;

    @Mock
    private MechanicServiceService mechanicService;

    @InjectMocks
    private MechanicServiceController mechanicServiceController;

    private ObjectMapper objectMapper;
    private UUID serviceId;
    private ServiceRequestDTO requestDTO;
    private ServiceResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(mechanicServiceController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        objectMapper = new ObjectMapper();
        serviceId = UUID.randomUUID();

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
    @DisplayName("POST /api/v1/services - Should create service successfully")
    void shouldCreateServiceSuccessfully() throws Exception {
        // Arrange
        when(mechanicService.create(any(ServiceRequestDTO.class))).thenReturn(responseDTO);

        // Act & Assert
        mockMvc.perform(post("/api/v1/services")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(serviceId.toString()))
                .andExpect(jsonPath("$.name").value("Troca de Óleo"))
                .andExpect(jsonPath("$.baseValue").value(150.00));

        verify(mechanicService, times(1)).create(any(ServiceRequestDTO.class));
    }

    @Test
    @DisplayName("POST /api/v1/services - Should return 400 when name is blank")
    void shouldReturnBadRequestWhenNameIsBlank() throws Exception {
        // Arrange
        requestDTO.setName("");

        // Act & Assert
        mockMvc.perform(post("/api/v1/services")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest());

        verify(mechanicService, never()).create(any(ServiceRequestDTO.class));
    }

    @Test
    @DisplayName("POST /api/v1/services - Should return 400 when baseValue is invalid")
    void shouldReturnBadRequestWhenBaseValueIsInvalid() throws Exception {
        // Arrange
        requestDTO.setBaseValue(BigDecimal.valueOf(-10.00));

        // Act & Assert
        mockMvc.perform(post("/api/v1/services")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest());

        verify(mechanicService, never()).create(any(ServiceRequestDTO.class));
    }

    @Test
    @DisplayName("POST /api/v1/services - Should return 400 when name already exists")
    void shouldReturnBadRequestWhenNameAlreadyExists() throws Exception {
        // Arrange
        when(mechanicService.create(any(ServiceRequestDTO.class)))
                .thenThrow(new ServiceException("Service name already registered"));

        // Act & Assert
        mockMvc.perform(post("/api/v1/services")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest());

        verify(mechanicService, times(1)).create(any(ServiceRequestDTO.class));
    }

    @Test
    @DisplayName("GET /api/v1/services/{id} - Should return service successfully")
    void shouldReturnServiceSuccessfully() throws Exception {
        // Arrange
        when(mechanicService.findById(any(UUID.class))).thenReturn(responseDTO);

        // Act & Assert
        mockMvc.perform(get("/api/v1/services/{id}", serviceId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(serviceId.toString()))
                .andExpect(jsonPath("$.name").value("Troca de Óleo"))
                .andExpect(jsonPath("$.baseValue").value(150.00));

        verify(mechanicService, times(1)).findById(serviceId);
    }

    @Test
    @DisplayName("GET /api/v1/services/{id} - Should return 404 when service not found")
    void shouldReturnNotFoundWhenServiceNotFound() throws Exception {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();
        when(mechanicService.findById(any(UUID.class)))
                .thenThrow(new ResourceNotFoundException("Service", "id", nonExistentId));

        // Act & Assert
        mockMvc.perform(get("/api/v1/services/{id}", nonExistentId))
                .andExpect(status().isNotFound());

        verify(mechanicService, times(1)).findById(nonExistentId);
    }

    @Test
    @DisplayName("GET /api/v1/services - Should return all services successfully")
    void shouldReturnAllServicesSuccessfully() throws Exception {
        // Arrange
        ServiceResponseDTO responseDTO2 = ServiceResponseDTO.builder()
                .id(UUID.randomUUID())
                .name("Alinhamento")
                .baseValue(BigDecimal.valueOf(80.00))
                .build();

        List<ServiceResponseDTO> services = List.of(responseDTO, responseDTO2);
        when(mechanicService.findAll()).thenReturn(services);

        // Act & Assert
        mockMvc.perform(get("/api/v1/services"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("Troca de Óleo"))
                .andExpect(jsonPath("$[1].name").value("Alinhamento"));

        verify(mechanicService, times(1)).findAll();
        verify(mechanicService, never()).findByName(anyString());
    }

    @Test
    @DisplayName("GET /api/v1/services?name= - Should filter services by name using LIKE")
    void shouldFilterServicesByNameUsingLike() throws Exception {
        // Arrange
        ServiceResponseDTO responseDTO2 = ServiceResponseDTO.builder()
                .id(UUID.randomUUID())
                .name("troca de óleo parcial")
                .baseValue(BigDecimal.valueOf(120.00))
                .build();

        List<ServiceResponseDTO> services = List.of(responseDTO, responseDTO2);
        when(mechanicService.findByName("troca")).thenReturn(services);

        // Act & Assert
        mockMvc.perform(get("/api/v1/services")
                        .param("name", "troca"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("Troca de Óleo"))
                .andExpect(jsonPath("$[1].name").value("troca de óleo parcial"));

        verify(mechanicService, times(1)).findByName("troca");
        verify(mechanicService, never()).findAll();
    }

    @Test
    @DisplayName("PUT /api/v1/services/{id} - Should update service successfully")
    void shouldUpdateServiceSuccessfully() throws Exception {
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

        when(mechanicService.update(eq(serviceId), any(ServiceRequestDTO.class)))
                .thenReturn(updatedResponseDTO);

        // Act & Assert
        mockMvc.perform(put("/api/v1/services/{id}", serviceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(serviceId.toString()))
                .andExpect(jsonPath("$.name").value("Troca de Óleo Completa"))
                .andExpect(jsonPath("$.baseValue").value(180.00));

        verify(mechanicService, times(1)).update(eq(serviceId), any(ServiceRequestDTO.class));
    }

    @Test
    @DisplayName("PUT /api/v1/services/{id} - Should return 404 when updating non-existing service")
    void shouldReturnNotFoundWhenUpdatingNonExistingService() throws Exception {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();
        when(mechanicService.update(eq(nonExistentId), any(ServiceRequestDTO.class)))
                .thenThrow(new ResourceNotFoundException("Service", "id", nonExistentId));

        // Act & Assert
        mockMvc.perform(put("/api/v1/services/{id}", nonExistentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isNotFound());

        verify(mechanicService, times(1)).update(eq(nonExistentId), any(ServiceRequestDTO.class));
    }

    @Test
    @DisplayName("PUT /api/v1/services/{id} - Should return 400 when updating with duplicate name")
    void shouldReturnBadRequestWhenUpdatingWithDuplicateName() throws Exception {
        // Arrange
        when(mechanicService.update(eq(serviceId), any(ServiceRequestDTO.class)))
                .thenThrow(new ServiceException("Service name already registered"));

        // Act & Assert
        mockMvc.perform(put("/api/v1/services/{id}", serviceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest());

        verify(mechanicService, times(1)).update(eq(serviceId), any(ServiceRequestDTO.class));
    }

    @Test
    @DisplayName("DELETE /api/v1/services/{id} - Should delete service successfully")
    void shouldDeleteServiceSuccessfully() throws Exception {
        // Arrange
        doNothing().when(mechanicService).delete(any(UUID.class));

        // Act & Assert
        mockMvc.perform(delete("/api/v1/services/{id}", serviceId))
                .andExpect(status().isNoContent());

        verify(mechanicService, times(1)).delete(serviceId);
    }

    @Test
    @DisplayName("DELETE /api/v1/services/{id} - Should return 404 when deleting non-existing service")
    void shouldReturnNotFoundWhenDeletingNonExistingService() throws Exception {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();
        doThrow(new ResourceNotFoundException("Service", "id", nonExistentId))
                .when(mechanicService).delete(any(UUID.class));

        // Act & Assert
        mockMvc.perform(delete("/api/v1/services/{id}", nonExistentId))
                .andExpect(status().isNotFound());

        verify(mechanicService, times(1)).delete(nonExistentId);
    }
}
