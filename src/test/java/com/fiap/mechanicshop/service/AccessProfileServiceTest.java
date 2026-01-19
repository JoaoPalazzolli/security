package com.fiap.mechanicshop.service;

import com.fiap.mechanicshop.dto.request.AccessProfileRequestDTO;
import com.fiap.mechanicshop.dto.response.AccessProfileResponseDTO;
import com.fiap.mechanicshop.exception.ResourceNotFoundException;
import com.fiap.mechanicshop.repository.AccessProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AccessProfileService.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@DisplayName("AccessProfileService Tests")
@ExtendWith(MockitoExtension.class)
class AccessProfileServiceTest {

    @Mock
    private AccessProfileRepository accessProfileRepository;

    private AccessProfileService service;

    @BeforeEach
    void setUp() {
        service = new AccessProfileService(accessProfileRepository);
    }

    @Test
    void findAll_shouldDelegateToRepository_andMapToResponseList() {
        // Arrange
        var entity1 = mock(com.fiap.mechanicshop.domain.model.AccessProfile.class);
        var entity2 = mock(com.fiap.mechanicshop.domain.model.AccessProfile.class);

        when(accessProfileRepository.findAll()).thenReturn(List.of(entity1, entity2));

        var dto1 = mock(AccessProfileResponseDTO.class);
        var dto2 = mock(AccessProfileResponseDTO.class);

        try (MockedStatic<com.fiap.mechanicshop.mapper.AccessProfileMapper> mapper =
                     mockStatic(com.fiap.mechanicshop.mapper.AccessProfileMapper.class)) {

            mapper.when(() -> com.fiap.mechanicshop.mapper.AccessProfileMapper.toListResponse(List.of(entity1, entity2)))
                    .thenReturn(List.of(dto1, dto2));

            // Act
            List<AccessProfileResponseDTO> result = service.findAll();

            // Assert
            assertNotNull(result);
            assertEquals(2, result.size());
            assertSame(dto1, result.get(0));
            assertSame(dto2, result.get(1));

            verify(accessProfileRepository).findAll();
            verifyNoMoreInteractions(accessProfileRepository);

            mapper.verify(() -> com.fiap.mechanicshop.mapper.AccessProfileMapper.toListResponse(List.of(entity1, entity2)));
            mapper.verifyNoMoreInteractions();
        }
    }

    @Test
    void findById_whenExists_shouldReturnMappedResponse() {
        // Arrange
        UUID id = UUID.randomUUID();
        var entity = mock(com.fiap.mechanicshop.domain.model.AccessProfile.class);
        when(accessProfileRepository.findById(id)).thenReturn(Optional.of(entity));

        var dto = mock(AccessProfileResponseDTO.class);

        try (MockedStatic<com.fiap.mechanicshop.mapper.AccessProfileMapper> mapper =
                     mockStatic(com.fiap.mechanicshop.mapper.AccessProfileMapper.class)) {

            mapper.when(() -> com.fiap.mechanicshop.mapper.AccessProfileMapper.toResponse(entity))
                    .thenReturn(dto);

            // Act
            AccessProfileResponseDTO result = service.findById(id);

            // Assert
            assertSame(dto, result);

            verify(accessProfileRepository).findById(id);
            verifyNoMoreInteractions(accessProfileRepository);

            mapper.verify(() -> com.fiap.mechanicshop.mapper.AccessProfileMapper.toResponse(entity));
            mapper.verifyNoMoreInteractions();
        }
    }

    @Test
    void findById_whenNotExists_shouldThrowResourceNotFoundException() {
        // Arrange
        UUID id = UUID.randomUUID();
        when(accessProfileRepository.findById(id)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(ResourceNotFoundException.class, () -> service.findById(id));

        verify(accessProfileRepository).findById(id);
        verifyNoMoreInteractions(accessProfileRepository);
    }

    @Test
    void updatePermissions_whenExists_shouldUpdateEntityAndSave() {
        // Arrange
        UUID id = UUID.randomUUID();
        AccessProfileRequestDTO request = mock(AccessProfileRequestDTO.class);

        var existing = mock(com.fiap.mechanicshop.domain.model.AccessProfile.class);
        when(accessProfileRepository.findById(id)).thenReturn(Optional.of(existing));

        var updated = mock(com.fiap.mechanicshop.domain.model.AccessProfile.class);

        try (MockedStatic<com.fiap.mechanicshop.mapper.AccessProfileMapper> mapper =
                     mockStatic(com.fiap.mechanicshop.mapper.AccessProfileMapper.class)) {

            mapper.when(() -> com.fiap.mechanicshop.mapper.AccessProfileMapper.updateEntityFromDTO(existing, request))
                    .thenReturn(updated);

            // Act
            service.updatePermissions(id, request);

            // Assert
            verify(accessProfileRepository).findById(id);
            verify(accessProfileRepository).save(updated);
            verifyNoMoreInteractions(accessProfileRepository);

            mapper.verify(() -> com.fiap.mechanicshop.mapper.AccessProfileMapper.updateEntityFromDTO(existing, request));
            mapper.verifyNoMoreInteractions();
        }
    }

    @Test
    void updatePermissions_whenNotExists_shouldThrowResourceNotFoundException() {
        // Arrange
        UUID id = UUID.randomUUID();
        AccessProfileRequestDTO request = mock(AccessProfileRequestDTO.class);

        when(accessProfileRepository.findById(id)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(ResourceNotFoundException.class, () -> service.updatePermissions(id, request));

        verify(accessProfileRepository).findById(id);
        verifyNoMoreInteractions(accessProfileRepository);
    }
}
