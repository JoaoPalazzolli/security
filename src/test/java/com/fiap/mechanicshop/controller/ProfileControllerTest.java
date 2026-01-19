package com.fiap.mechanicshop.controller;

import com.fiap.mechanicshop.controller.admin.ProfileController;
import com.fiap.mechanicshop.dto.request.ProfileRequestDTO;
import com.fiap.mechanicshop.dto.response.ProfileResponseDTO;
import com.fiap.mechanicshop.service.ProfileService;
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
 * Unit tests for ProfileControllerImpl.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@DisplayName("ProfileControllerImpl Tests")
@ExtendWith(MockitoExtension.class)
class ProfileControllerTest {

    @Mock
    private ProfileService profileService;

    private ProfileController controller;

    @BeforeEach
    void setUp() {
        controller = new ProfileController(profileService);
    }

    @Test
    void findAll_shouldDelegateToService_andReturnOkWithBody() {
        List<ProfileResponseDTO> body = List.of(mock(ProfileResponseDTO.class), mock(ProfileResponseDTO.class));
        when(profileService.findAll()).thenReturn(body);

        ResponseEntity<List<ProfileResponseDTO>> response = controller.findAll();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(body, response.getBody());

        verify(profileService).findAll();
        verifyNoMoreInteractions(profileService);
    }

    @Test
    void findById_shouldDelegateToService_andReturnOkWithBody() {
        UUID id = UUID.randomUUID();
        ProfileResponseDTO body = mock(ProfileResponseDTO.class);
        when(profileService.findById(id)).thenReturn(body);

        ResponseEntity<ProfileResponseDTO> response = controller.findById(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(body, response.getBody());

        verify(profileService).findById(id);
        verifyNoMoreInteractions(profileService);
    }

    @Test
    void create_shouldDelegateToService_andReturnCreated() {
        ProfileRequestDTO request = mock(ProfileRequestDTO.class);

        ResponseEntity<Void> response = controller.create(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNull(response.getBody());

        verify(profileService).create(request);
        verifyNoMoreInteractions(profileService);
    }

    @Test
    void updateName_shouldDelegateToService_andReturnNoContent() {
        UUID id = UUID.randomUUID();
        ProfileRequestDTO request = mock(ProfileRequestDTO.class);

        ResponseEntity<Void> response = controller.updateName(id, request);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());

        verify(profileService).updateName(id, request);
        verifyNoMoreInteractions(profileService);
    }

    @Test
    void addProfileToUser_shouldDelegateToService_andReturnNoContent() {
        UUID profileId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        ResponseEntity<Void> response = controller.addProfileToUser(profileId, userId);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());

        verify(profileService).addProfileToUser(profileId, userId);
        verifyNoMoreInteractions(profileService);
    }

    @Test
    void deleteProfileToUser_shouldDelegateToService_andReturnNoContent() {
        UUID profileId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        ResponseEntity<Void> response = controller.deleteProfileToUser(profileId, userId);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());

        verify(profileService).deleteProfileToUser(profileId, userId);
        verifyNoMoreInteractions(profileService);
    }

    @Test
    void delete_shouldDelegateToService_andReturnNoContent() {
        UUID profileId = UUID.randomUUID();

        ResponseEntity<Void> response = controller.delete(profileId);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());

        verify(profileService).delete(profileId);
        verifyNoMoreInteractions(profileService);
    }
}
