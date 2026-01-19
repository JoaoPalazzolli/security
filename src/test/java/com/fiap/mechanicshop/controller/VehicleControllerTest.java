package com.fiap.mechanicshop.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fiap.mechanicshop.dto.request.VehicleRequestDTO;
import com.fiap.mechanicshop.dto.response.VehicleResponseDTO;
import com.fiap.mechanicshop.exception.GlobalExceptionHandler;
import com.fiap.mechanicshop.exception.ResourceNotFoundException;
import com.fiap.mechanicshop.exception.VehicleException;
import com.fiap.mechanicshop.service.VehicleService;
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

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for VehicleController.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("VehicleController Tests")
class VehicleControllerTest {

    private MockMvc mockMvc;

    @Mock
    private VehicleService vehicleService;

    @InjectMocks
    private VehicleController vehicleController;

    private ObjectMapper objectMapper;
    private UUID customerId;
    private UUID vehicleId;
    private VehicleRequestDTO requestDTO;
    private VehicleResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(vehicleController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        objectMapper = new ObjectMapper();
        customerId = UUID.randomUUID();
        vehicleId = UUID.randomUUID();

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
    @DisplayName("Given valid vehicle data, When posting to create endpoint, Then should return 201 with created vehicle")
    void givenValidVehicleData_whenPostingToCreateEndpoint_thenShouldReturn201WithCreatedVehicle() throws Exception {
        // Arrange
        when(vehicleService.create(any(VehicleRequestDTO.class))).thenReturn(responseDTO);

        // Act & Assert
        mockMvc.perform(post("/api/v1/vehicles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(vehicleId.toString()))
                .andExpect(jsonPath("$.plate").value("ABC1234"))
                .andExpect(jsonPath("$.brand").value("Toyota"))
                .andExpect(jsonPath("$.model").value("Corolla"))
                .andExpect(jsonPath("$.year").value(2023));

        verify(vehicleService).create(any(VehicleRequestDTO.class));
    }

    @Test
    @DisplayName("Given invalid plate format, When posting to create endpoint, Then should return 400")
    void givenInvalidPlateFormat_whenPostingToCreateEndpoint_thenShouldReturn400() throws Exception {
        // Arrange
        VehicleRequestDTO invalidRequest = VehicleRequestDTO.builder()
                .customerId(customerId)
                .plate("INVALID")
                .brand("Toyota")
                .model("Corolla")
                .year((short) 2023)
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/v1/vehicles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));

        verify(vehicleService, never()).create(any(VehicleRequestDTO.class));
    }

    @Test
    @DisplayName("Given missing required fields, When posting to create endpoint, Then should return 400 with errors")
    void givenMissingRequiredFields_whenPostingToCreateEndpoint_thenShouldReturn400WithErrors() throws Exception {
        // Arrange
        VehicleRequestDTO invalidRequest = VehicleRequestDTO.builder().build();

        // Act & Assert
        mockMvc.perform(post("/api/v1/vehicles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors").isArray());

        verify(vehicleService, never()).create(any(VehicleRequestDTO.class));
    }

    @Test
    @DisplayName("Given duplicate plate, When posting to create endpoint, Then should return 400 with error message")
    void givenDuplicatePlate_whenPostingToCreateEndpoint_thenShouldReturn400WithErrorMessage() throws Exception {
        // Arrange
        when(vehicleService.create(any(VehicleRequestDTO.class)))
                .thenThrow(new VehicleException("Placa já cadastrada: ABC1234"));

        // Act & Assert
        mockMvc.perform(post("/api/v1/vehicles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("Placa já cadastrada")));

        verify(vehicleService).create(any(VehicleRequestDTO.class));
    }

    @Test
    @DisplayName("Given existing vehicle ID, When getting by ID, Then should return 200 with vehicle")
    void givenExistingVehicleId_whenGettingById_thenShouldReturn200WithVehicle() throws Exception {
        // Arrange
        when(vehicleService.findByPlate("ABC1234")).thenReturn(responseDTO);

        // Act & Assert
        mockMvc.perform(get("/api/v1/vehicles/{plate}", "ABC1234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(vehicleId.toString()))
                .andExpect(jsonPath("$.plate").value("ABC1234"));

        verify(vehicleService).findByPlate("ABC1234");
    }

    @Test
    @DisplayName("Given non-existent vehicle ID, When getting by ID, Then should return 404")
    void givenNonExistentVehicleId_whenGettingById_thenShouldReturn404() throws Exception {
        // Arrange
        when(vehicleService.findByPlate("ABC1234"))
                .thenThrow(new ResourceNotFoundException("Vehicle", "plate", "ABC1234"));

        // Act & Assert
        mockMvc.perform(get("/api/v1/vehicles/{plate}", "ABC1234"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));

        verify(vehicleService).findByPlate("ABC1234");
    }

    @Test
    @DisplayName("Given vehicles in database, When getting all vehicles, Then should return 200 with list")
    void givenVehiclesInDatabase_whenGettingAllVehicles_thenShouldReturn200WithList() throws Exception {
        // Arrange
        List<VehicleResponseDTO> vehicles = Arrays.asList(responseDTO);
        when(vehicleService.findAll()).thenReturn(vehicles);

        // Act & Assert
        mockMvc.perform(get("/api/v1/vehicles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(vehicleId.toString()));

        verify(vehicleService).findAll();
    }

    @Test
    @DisplayName("Given customer ID, When getting vehicles by customer, Then should return 200 with customer vehicles")
    void givenCustomerId_whenGettingVehiclesByCustomer_thenShouldReturn200WithCustomerVehicles() throws Exception {
        // Arrange
        List<VehicleResponseDTO> vehicles = Arrays.asList(responseDTO);
        when(vehicleService.findByCustomerId(customerId)).thenReturn(vehicles);

        // Act & Assert
        mockMvc.perform(get("/api/v1/vehicles")
                .param("customerId", customerId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].customerId").value(customerId.toString()));

        verify(vehicleService).findByCustomerId(customerId);
        verify(vehicleService, never()).findAll();
    }

    @Test
    @DisplayName("Given valid update data, When putting to update endpoint, Then should return 200 with updated vehicle")
    void givenValidUpdateData_whenPuttingToUpdateEndpoint_thenShouldReturn200WithUpdatedVehicle() throws Exception {
        // Arrange
        when(vehicleService.update(eq("ABC1234"), any(VehicleRequestDTO.class)))
                .thenReturn(responseDTO);

        // Act & Assert
        mockMvc.perform(put("/api/v1/vehicles/{plate}", "ABC1234")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(vehicleId.toString()))
                .andExpect(jsonPath("$.plate").value("ABC1234"));

        verify(vehicleService).update(eq("ABC1234"), any(VehicleRequestDTO.class));
    }

    @Test
    @DisplayName("Given non-existent vehicle ID, When putting to update endpoint, Then should return 404")
    void givenNonExistentVehicleId_whenPuttingToUpdateEndpoint_thenShouldReturn404() throws Exception {
        // Arrange
        when(vehicleService.update(eq("ABC1234"), any(VehicleRequestDTO.class)))
                .thenThrow(new ResourceNotFoundException("Vehicle", "plate", "ABC1234"));

        // Act & Assert
        mockMvc.perform(put("/api/v1/vehicles/{plate}", "ABC1234")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        verify(vehicleService).update(eq("ABC1234"), any(VehicleRequestDTO.class));
    }

    @Test
    @DisplayName("Given existing vehicle ID, When deleting vehicle, Then should return 204")
    void givenExistingVehicleId_whenDeletingVehicle_thenShouldReturn204() throws Exception {
        // Arrange
        doNothing().when(vehicleService).delete("ABC1234");

        // Act & Assert
        mockMvc.perform(delete("/api/v1/vehicles/{plate}", "ABC1234"))
                .andExpect(status().isNoContent());

        verify(vehicleService).delete("ABC1234");
    }

    @Test
    @DisplayName("Given non-existent vehicle ID, When deleting vehicle, Then should return 404")
    void givenNonExistentVehicleId_whenDeletingVehicle_thenShouldReturn404() throws Exception {
        // Arrange
        doThrow(new ResourceNotFoundException("Vehicle", "plate", "ABC1234"))
                .when(vehicleService).delete("ABC1234");

        // Act & Assert
        mockMvc.perform(delete("/api/v1/vehicles/{plate}", "ABC1234"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        verify(vehicleService).delete("ABC1234");
    }

    @Test
    @DisplayName("Given old Brazilian plate format ABC1234, When posting to create endpoint, Then should accept and return 201")
    void givenOldBrazilianPlateFormat_whenPostingToCreateEndpoint_thenShouldAcceptAndReturn201() throws Exception {
        // Arrange
        requestDTO.setPlate("XYZ9876");
        when(vehicleService.create(any(VehicleRequestDTO.class))).thenReturn(responseDTO);

        // Act & Assert
        mockMvc.perform(post("/api/v1/vehicles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated());

        verify(vehicleService).create(any(VehicleRequestDTO.class));
    }

    @Test
    @DisplayName("Given Mercosul plate format ABC1D23, When posting to create endpoint, Then should accept and return 201")
    void givenMercoSulPlateFormat_whenPostingToCreateEndpoint_thenShouldAcceptAndReturn201() throws Exception {
        // Arrange
        requestDTO.setPlate("ABC1D23");
        when(vehicleService.create(any(VehicleRequestDTO.class))).thenReturn(responseDTO);

        // Act & Assert
        mockMvc.perform(post("/api/v1/vehicles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated());

        verify(vehicleService).create(any(VehicleRequestDTO.class));
    }

    @Test
    @DisplayName("Given plate with lowercase letters, When posting to create endpoint, Then should reject with 400")
    void givenPlateWithLowercaseLetters_whenPostingToCreateEndpoint_thenShouldRejectWith400() throws Exception {
        // Arrange
        requestDTO.setPlate("abc1234");

        // Act & Assert
        mockMvc.perform(post("/api/v1/vehicles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors[0]").value(containsString("Placa inválida")));

        verify(vehicleService, never()).create(any(VehicleRequestDTO.class));
    }

    @Test
    @DisplayName("Given plate with invalid format, When posting to create endpoint, Then should reject with 400")
    void givenPlateWithInvalidFormat_whenPostingToCreateEndpoint_thenShouldRejectWith400() throws Exception {
        // Arrange
        requestDTO.setPlate("INVALID");

        // Act & Assert
        mockMvc.perform(post("/api/v1/vehicles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors[0]").value(containsString("Placa inválida")));

        verify(vehicleService, never()).create(any(VehicleRequestDTO.class));
    }

    @Test
    @DisplayName("Given plate with numbers in wrong position, When posting to create endpoint, Then should reject with 400")
    void givenPlateWithNumbersInWrongPosition_whenPostingToCreateEndpoint_thenShouldRejectWith400() throws Exception {
        // Arrange
        requestDTO.setPlate("1BC1234");

        // Act & Assert
        mockMvc.perform(post("/api/v1/vehicles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(vehicleService, never()).create(any(VehicleRequestDTO.class));
    }

    @Test
    @DisplayName("Given empty plate, When posting to create endpoint, Then should reject with 400")
    void givenEmptyPlate_whenPostingToCreateEndpoint_thenShouldRejectWith400() throws Exception {
        // Arrange
        requestDTO.setPlate("");

        // Act & Assert
        mockMvc.perform(post("/api/v1/vehicles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors").isArray());

        verify(vehicleService, never()).create(any(VehicleRequestDTO.class));
    }

    @Test
    @DisplayName("Given null plate, When posting to create endpoint, Then should reject with 400")
    void givenNullPlate_whenPostingToCreateEndpoint_thenShouldRejectWith400() throws Exception {
        // Arrange
        requestDTO.setPlate(null);

        // Act & Assert
        mockMvc.perform(post("/api/v1/vehicles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(vehicleService, never()).create(any(VehicleRequestDTO.class));
    }

    @Test
    @DisplayName("Given plate shorter than 7 characters, When posting to create endpoint, Then should reject with 400")
    void givenPlateShorterThan7Characters_whenPostingToCreateEndpoint_thenShouldRejectWith400() throws Exception {
        // Arrange
        requestDTO.setPlate("ABC123");

        // Act & Assert
        mockMvc.perform(post("/api/v1/vehicles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(vehicleService, never()).create(any(VehicleRequestDTO.class));
    }

    @Test
    @DisplayName("Given plate longer than 7 characters, When posting to create endpoint, Then should reject with 400")
    void givenPlateLongerThan7Characters_whenPostingToCreateEndpoint_thenShouldRejectWith400() throws Exception {
        // Arrange
        requestDTO.setPlate("ABC12345");

        // Act & Assert
        mockMvc.perform(post("/api/v1/vehicles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(vehicleService, never()).create(any(VehicleRequestDTO.class));
    }

    @Test
    @DisplayName("Given plate with special characters, When posting to create endpoint, Then should reject with 400")
    void givenPlateWithSpecialCharacters_whenPostingToCreateEndpoint_thenShouldRejectWith400() throws Exception {
        // Arrange
        requestDTO.setPlate("ABC@123");

        // Act & Assert
        mockMvc.perform(post("/api/v1/vehicles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(vehicleService, never()).create(any(VehicleRequestDTO.class));
    }
}

