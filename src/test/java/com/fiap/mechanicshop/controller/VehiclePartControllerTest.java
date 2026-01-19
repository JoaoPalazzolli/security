package com.fiap.mechanicshop.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fiap.mechanicshop.dto.request.VehiclePartRequestDTO;
import com.fiap.mechanicshop.dto.response.VehiclePartResponseDTO;
import com.fiap.mechanicshop.exception.GlobalExceptionHandler;
import com.fiap.mechanicshop.exception.ResourceNotFoundException;
import com.fiap.mechanicshop.exception.VehiclePartException;
import com.fiap.mechanicshop.service.VehiclePartService;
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
import java.util.Arrays;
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
 * Unit tests for VehiclePartController.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("VehiclePartController Tests")
class VehiclePartControllerTest {

    private MockMvc mockMvc;

    @Mock
    private VehiclePartService vehiclePartService;

    @InjectMocks
    private VehiclePartController vehiclePartController;

    private ObjectMapper objectMapper;
    private UUID vehiclePartId;
    private VehiclePartRequestDTO requestDTO;
    private VehiclePartResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        // Given / Arrange
        mockMvc = MockMvcBuilders
                .standaloneSetup(vehiclePartController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        objectMapper = new ObjectMapper();
        vehiclePartId = UUID.randomUUID();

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
    @DisplayName("POST /api/v1/vehicle-parts - Should create vehicle part successfully")
    void shouldCreateVehiclePartSuccessfully() throws Exception {
        // Given / Arrange
        when(vehiclePartService.create(any(VehiclePartRequestDTO.class))).thenReturn(responseDTO);

        // When / Act
        var resultActions = mockMvc.perform(post("/api/v1/vehicle-parts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)));

        // Then / Assert
        resultActions
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(vehiclePartId.toString()))
                .andExpect(jsonPath("$.name").value("Filtro de Óleo"))
                .andExpect(jsonPath("$.stockQuantity").value(10))
                .andExpect(jsonPath("$.baseValue").value(45.50));

        verify(vehiclePartService, times(1)).create(any(VehiclePartRequestDTO.class));
    }

    @Test
    @DisplayName("POST /api/v1/vehicle-parts - Should return 400 when name is blank")
    void shouldReturnBadRequestWhenNameIsBlank() throws Exception {
        // Given / Arrange
        requestDTO.setName("");

        // When / Act
        var resultActions = mockMvc.perform(post("/api/v1/vehicle-parts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)));

        // Then / Assert
        resultActions.andExpect(status().isBadRequest());

        verify(vehiclePartService, never()).create(any(VehiclePartRequestDTO.class));
    }

    @Test
    @DisplayName("POST /api/v1/vehicle-parts - Should return 400 when stockQuantity is negative")
    void shouldReturnBadRequestWhenStockQuantityIsNegative() throws Exception {
        // Given / Arrange
        requestDTO.setStockQuantity(-5);

        // When / Act
        var resultActions = mockMvc.perform(post("/api/v1/vehicle-parts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)));

        // Then / Assert
        resultActions.andExpect(status().isBadRequest());

        verify(vehiclePartService, never()).create(any(VehiclePartRequestDTO.class));
    }

    @Test
    @DisplayName("POST /api/v1/vehicle-parts - Should return 400 when baseValue is invalid")
    void shouldReturnBadRequestWhenBaseValueIsInvalid() throws Exception {
        // Given / Arrange
        requestDTO.setBaseValue(BigDecimal.valueOf(-10.00));

        // When / Act
        var resultActions = mockMvc.perform(post("/api/v1/vehicle-parts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)));

        // Then / Assert
        resultActions.andExpect(status().isBadRequest());

        verify(vehiclePartService, never()).create(any(VehiclePartRequestDTO.class));
    }

    @Test
    @DisplayName("POST /api/v1/vehicle-parts - Should return 400 when name already exists")
    void shouldReturnBadRequestWhenNameAlreadyExists() throws Exception {
        // Given / Arrange
        when(vehiclePartService.create(any(VehiclePartRequestDTO.class)))
                .thenThrow(new VehiclePartException("Vehicle part name already registered"));

        // When / Act
        var resultActions = mockMvc.perform(post("/api/v1/vehicle-parts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)));

        // Then / Assert
        resultActions.andExpect(status().isBadRequest());

        verify(vehiclePartService, times(1)).create(any(VehiclePartRequestDTO.class));
    }

    @Test
    @DisplayName("GET /api/v1/vehicle-parts/{id} - Should return vehicle part successfully")
    void shouldReturnVehiclePartSuccessfully() throws Exception {
        // Given / Arrange
        when(vehiclePartService.findById(any(UUID.class))).thenReturn(responseDTO);

        // When / Act
        var resultActions = mockMvc.perform(get("/api/v1/vehicle-parts/{id}", vehiclePartId));

        // Then / Assert
        resultActions
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(vehiclePartId.toString()))
                .andExpect(jsonPath("$.name").value("Filtro de Óleo"))
                .andExpect(jsonPath("$.stockQuantity").value(10))
                .andExpect(jsonPath("$.baseValue").value(45.50));

        verify(vehiclePartService, times(1)).findById(vehiclePartId);
    }

    @Test
    @DisplayName("GET /api/v1/vehicle-parts/{id} - Should return 404 when vehicle part not found")
    void shouldReturnNotFoundWhenVehiclePartNotFound() throws Exception {
        // Given / Arrange
        UUID nonExistentId = UUID.randomUUID();
        when(vehiclePartService.findById(any(UUID.class)))
                .thenThrow(new ResourceNotFoundException("VehiclePart", "id", nonExistentId));

        // When / Act
        var resultActions = mockMvc.perform(get("/api/v1/vehicle-parts/{id}", nonExistentId));

        // Then / Assert
        resultActions.andExpect(status().isNotFound());

        verify(vehiclePartService, times(1)).findById(nonExistentId);
    }

    @Test
    @DisplayName("GET /api/v1/vehicle-parts - Should return all vehicle parts successfully")
    void shouldReturnAllVehiclePartsSuccessfully() throws Exception {
        // Given / Arrange
        VehiclePartResponseDTO responseDTO2 = VehiclePartResponseDTO.builder()
                .id(UUID.randomUUID())
                .name("Pastilha de Freio")
                .stockQuantity(20)
                .baseValue(BigDecimal.valueOf(85.00))
                .build();

        List<VehiclePartResponseDTO> vehicleParts = Arrays.asList(responseDTO, responseDTO2);
        when(vehiclePartService.findAll()).thenReturn(vehicleParts);

        // When / Act
        var resultActions = mockMvc.perform(get("/api/v1/vehicle-parts"));

        // Then / Assert
        resultActions
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("Filtro de Óleo"))
                .andExpect(jsonPath("$[1].name").value("Pastilha de Freio"));

        verify(vehiclePartService, times(1)).findAll();
    }

    @Test
    @DisplayName("GET /api/v1/vehicle-parts - Should return empty list when no vehicle parts exist")
    void shouldReturnEmptyListWhenNoVehiclePartsExist() throws Exception {
        // Given / Arrange
        when(vehiclePartService.findAll()).thenReturn(List.of());

        // When / Act
        var resultActions = mockMvc.perform(get("/api/v1/vehicle-parts"));

        // Then / Assert
        resultActions
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        verify(vehiclePartService, times(1)).findAll();
    }

    @Test
    @DisplayName("PUT /api/v1/vehicle-parts/{id} - Should update vehicle part successfully")
    void shouldUpdateVehiclePartSuccessfully() throws Exception {
        // Given / Arrange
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

        when(vehiclePartService.update(eq(vehiclePartId), any(VehiclePartRequestDTO.class)))
                .thenReturn(updatedResponseDTO);

        // When / Act
        var resultActions = mockMvc.perform(put("/api/v1/vehicle-parts/{id}", vehiclePartId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequestDTO)));

        // Then / Assert
        resultActions
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(vehiclePartId.toString()))
                .andExpect(jsonPath("$.name").value("Filtro de Óleo Atualizado"))
                .andExpect(jsonPath("$.stockQuantity").value(15))
                .andExpect(jsonPath("$.baseValue").value(50.00));

        verify(vehiclePartService, times(1)).update(eq(vehiclePartId), any(VehiclePartRequestDTO.class));
    }

    @Test
    @DisplayName("PUT /api/v1/vehicle-parts/{id} - Should return 404 when updating non-existing vehicle part")
    void shouldReturnNotFoundWhenUpdatingNonExistingVehiclePart() throws Exception {
        // Given / Arrange
        UUID nonExistentId = UUID.randomUUID();
        when(vehiclePartService.update(eq(nonExistentId), any(VehiclePartRequestDTO.class)))
                .thenThrow(new ResourceNotFoundException("VehiclePart", "id", nonExistentId));

        // When / Act
        var resultActions = mockMvc.perform(put("/api/v1/vehicle-parts/{id}", nonExistentId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)));

        // Then / Assert
        resultActions.andExpect(status().isNotFound());

        verify(vehiclePartService, times(1)).update(eq(nonExistentId), any(VehiclePartRequestDTO.class));
    }

    @Test
    @DisplayName("PUT /api/v1/vehicle-parts/{id} - Should return 400 when updating with duplicate name")
    void shouldReturnBadRequestWhenUpdatingWithDuplicateName() throws Exception {
        // Given / Arrange
        when(vehiclePartService.update(eq(vehiclePartId), any(VehiclePartRequestDTO.class)))
                .thenThrow(new VehiclePartException("Vehicle part name already registered"));

        // When / Act
        var resultActions = mockMvc.perform(put("/api/v1/vehicle-parts/{id}", vehiclePartId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)));

        // Then / Assert
        resultActions.andExpect(status().isBadRequest());

        verify(vehiclePartService, times(1)).update(eq(vehiclePartId), any(VehiclePartRequestDTO.class));
    }

    @Test
    @DisplayName("DELETE /api/v1/vehicle-parts/{id} - Should delete vehicle part successfully")
    void shouldDeleteVehiclePartSuccessfully() throws Exception {
        // Given / Arrange
        doNothing().when(vehiclePartService).delete(any(UUID.class));

        // When / Act
        var resultActions = mockMvc.perform(delete("/api/v1/vehicle-parts/{id}", vehiclePartId));

        // Then / Assert
        resultActions.andExpect(status().isNoContent());

        verify(vehiclePartService, times(1)).delete(vehiclePartId);
    }

    @Test
    @DisplayName("DELETE /api/v1/vehicle-parts/{id} - Should return 404 when deleting non-existing vehicle part")
    void shouldReturnNotFoundWhenDeletingNonExistingVehiclePart() throws Exception {
        // Given / Arrange
        UUID nonExistentId = UUID.randomUUID();
        doThrow(new ResourceNotFoundException("VehiclePart", "id", nonExistentId))
                .when(vehiclePartService).delete(any(UUID.class));

        // When / Act
        var resultActions = mockMvc.perform(delete("/api/v1/vehicle-parts/{id}", nonExistentId));

        // Then / Assert
        resultActions.andExpect(status().isNotFound());

        verify(vehiclePartService, times(1)).delete(nonExistentId);
    }
}
