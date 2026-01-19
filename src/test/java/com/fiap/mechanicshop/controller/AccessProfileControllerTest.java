package com.fiap.mechanicshop.controller;

import com.fiap.mechanicshop.controller.admin.AccessProfileController;
import com.fiap.mechanicshop.dto.request.AccessProfileRequestDTO;
import com.fiap.mechanicshop.dto.response.AccessProfileResponseDTO;
import com.fiap.mechanicshop.service.AccessProfileService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AccessProfileControllerImpl.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@DisplayName("AccessProfileControllerImpl Tests")
@ExtendWith(MockitoExtension.class)
class AccessProfileControllerTest {

    @Mock
    private AccessProfileService accessProfileService;

    private AccessProfileController controller;

    @BeforeEach
    void setUp() {
        controller = new AccessProfileController(accessProfileService);
    }

    @Test
    void findAll_shouldReturnOkWithBodyAndDelegateToService() {
        List<AccessProfileResponseDTO> list = List.of(mock(AccessProfileResponseDTO.class));
        when(accessProfileService.findAll()).thenReturn(list);

        ResponseEntity<List<AccessProfileResponseDTO>> response = controller.findAll();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(list, response.getBody());

        verify(accessProfileService).findAll();
        verifyNoMoreInteractions(accessProfileService);
    }

    @Test
    void findById_shouldReturnOkWithBodyAndDelegateToService() {
        UUID id = UUID.randomUUID();
        AccessProfileResponseDTO dto = mock(AccessProfileResponseDTO.class);

        when(accessProfileService.findById(id)).thenReturn(dto);

        ResponseEntity<AccessProfileResponseDTO> response = controller.findById(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(dto, response.getBody());

        verify(accessProfileService).findById(id);
        verifyNoMoreInteractions(accessProfileService);
    }

    @Test
    void updatePermissions_shouldDelegateToServiceAndReturnNoContent() {
        UUID id = UUID.randomUUID();
        AccessProfileRequestDTO request = mock(AccessProfileRequestDTO.class);

        ResponseEntity<Void> response = controller.updatePermissions(id, request);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());

        verify(accessProfileService).updatePermissions(id, request);
        verifyNoMoreInteractions(accessProfileService);
    }
}
