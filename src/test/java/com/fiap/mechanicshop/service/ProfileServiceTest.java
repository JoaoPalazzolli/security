package com.fiap.mechanicshop.service;

import com.fiap.mechanicshop.domain.model.Profile;
import com.fiap.mechanicshop.domain.model.User;
import com.fiap.mechanicshop.domain.model.enums.UserRole;
import com.fiap.mechanicshop.dto.request.ProfileRequestDTO;
import com.fiap.mechanicshop.dto.response.ProfileResponseDTO;
import com.fiap.mechanicshop.exception.ConflictException;
import com.fiap.mechanicshop.exception.ResourceNotFoundException;
import com.fiap.mechanicshop.mapper.ProfileMapper;
import com.fiap.mechanicshop.repository.ProfileRepository;
import com.fiap.mechanicshop.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ProfileService.
 */
@DisplayName("ProfileService Tests")
@ExtendWith(MockitoExtension.class)
class ProfileServiceTest {

    @Mock
    private ProfileRepository profileRepository;

    @Mock
    private UserRepository userRepository;

    private ProfileService service;

    @BeforeEach
    void setUp() {
        service = new ProfileService(profileRepository, userRepository);
    }

    @Test
    void findAll_shouldReturnMappedList() {
        List<Profile> entities = List.of(mock(Profile.class), mock(Profile.class));
        when(profileRepository.findAll()).thenReturn(entities);

        List<ProfileResponseDTO> mapped = List.of(mock(ProfileResponseDTO.class), mock(ProfileResponseDTO.class));

        try (MockedStatic<ProfileMapper> mapper = mockStatic(ProfileMapper.class)) {
            mapper.when(() -> ProfileMapper.toListResponse(entities)).thenReturn(mapped);

            List<ProfileResponseDTO> result = service.findAll();

            assertSame(mapped, result);

            verify(profileRepository).findAll();
            verifyNoMoreInteractions(profileRepository);
            verifyNoInteractions(userRepository);

            mapper.verify(() -> ProfileMapper.toListResponse(entities));
            mapper.verifyNoMoreInteractions();
        }
    }

    @Test
    void findById_whenExists_shouldReturnMappedResponse() {
        UUID id = UUID.randomUUID();

        Profile entity = mock(Profile.class);
        when(profileRepository.findById(id)).thenReturn(Optional.of(entity));

        ProfileResponseDTO response = mock(ProfileResponseDTO.class);

        try (MockedStatic<ProfileMapper> mapper = mockStatic(ProfileMapper.class)) {
            mapper.when(() -> ProfileMapper.toResponse(entity)).thenReturn(response);

            ProfileResponseDTO result = service.findById(id);

            assertSame(response, result);

            verify(profileRepository).findById(id);
            verifyNoMoreInteractions(profileRepository);
            verifyNoInteractions(userRepository);

            mapper.verify(() -> ProfileMapper.toResponse(entity));
            mapper.verifyNoMoreInteractions();
        }
    }

    @Test
    void findById_whenNotFound_shouldThrowResourceNotFoundException() {
        UUID id = UUID.randomUUID();
        when(profileRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(id));

        verify(profileRepository).findById(id);
        verifyNoMoreInteractions(profileRepository);
        verifyNoInteractions(userRepository);
    }

    @Test
    void create_whenNameAlreadyExists_shouldThrowConflictException_andNotSave() {
        ProfileRequestDTO request = mock(ProfileRequestDTO.class);
        when(request.name()).thenReturn(UserRole.ADMINISTRATOR);

        when(profileRepository.existsByName(UserRole.ADMINISTRATOR)).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.create(request));

        verify(profileRepository).existsByName(UserRole.ADMINISTRATOR);
        verify(profileRepository, never()).save(any(Profile.class));
        verifyNoMoreInteractions(profileRepository);
        verifyNoInteractions(userRepository);
    }

    @Test
    void create_whenValid_shouldMapInitAccessProfileAndSave() {
        ProfileRequestDTO request = mock(ProfileRequestDTO.class);
        when(request.name()).thenReturn(UserRole.MECHANIC);

        when(profileRepository.existsByName(UserRole.MECHANIC)).thenReturn(false);

        Profile entity = new Profile(); // real object so we can assert accessProfile linkage

        try (MockedStatic<ProfileMapper> mapper = mockStatic(ProfileMapper.class)) {
            mapper.when(() -> ProfileMapper.toEntity(request)).thenReturn(entity);

            service.create(request);

            assertNotNull(entity.getAccessProfile());
            assertSame(entity, entity.getAccessProfile().getProfile());

            verify(profileRepository).existsByName(UserRole.MECHANIC);
            verify(profileRepository).save(entity);
            verifyNoMoreInteractions(profileRepository);
            verifyNoInteractions(userRepository);

            mapper.verify(() -> ProfileMapper.toEntity(request));
            mapper.verifyNoMoreInteractions();
        }
    }

    @Test
    void updateName_whenNameAlreadyExists_shouldThrowConflictException_andNotUpdate() {
        UUID id = UUID.randomUUID();

        ProfileRequestDTO request = mock(ProfileRequestDTO.class);
        when(request.name()).thenReturn(UserRole.RECEPTIONIST);

        when(profileRepository.existsByName(UserRole.RECEPTIONIST)).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.updateName(id, request));

        verify(profileRepository).existsByName(UserRole.RECEPTIONIST);
        verify(profileRepository, never()).updateNameById(any(UUID.class), any(UserRole.class));
        verifyNoMoreInteractions(profileRepository);
        verifyNoInteractions(userRepository);
    }

    @Test
    void updateName_whenNoRowsUpdated_shouldThrowResourceNotFoundException() {
        UUID id = UUID.randomUUID();

        ProfileRequestDTO request = mock(ProfileRequestDTO.class);
        when(request.name()).thenReturn(UserRole.CUSTOMER);

        when(profileRepository.existsByName(UserRole.CUSTOMER)).thenReturn(false);
        when(profileRepository.updateNameById(id, UserRole.CUSTOMER)).thenReturn(0);

        assertThrows(ResourceNotFoundException.class, () -> service.updateName(id, request));

        verify(profileRepository).existsByName(UserRole.CUSTOMER);
        verify(profileRepository).updateNameById(id, UserRole.CUSTOMER);
        verifyNoMoreInteractions(profileRepository);
        verifyNoInteractions(userRepository);
    }

    @Test
    void updateName_whenRowsUpdated_shouldSucceed() {
        UUID id = UUID.randomUUID();

        ProfileRequestDTO request = mock(ProfileRequestDTO.class);
        when(request.name()).thenReturn(UserRole.CUSTOMER);

        when(profileRepository.existsByName(UserRole.CUSTOMER)).thenReturn(false);
        when(profileRepository.updateNameById(id, UserRole.CUSTOMER)).thenReturn(1);

        assertDoesNotThrow(() -> service.updateName(id, request));

        verify(profileRepository).existsByName(UserRole.CUSTOMER);
        verify(profileRepository).updateNameById(id, UserRole.CUSTOMER);
        verifyNoMoreInteractions(profileRepository);
        verifyNoInteractions(userRepository);
    }

    @Test
    void addProfileToUser_whenAlreadyAssigned_shouldThrowConflictException() {
        UUID profileId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        when(profileRepository.existsByIdAndUsersId(profileId, userId)).thenReturn(true);

        ConflictException ex = assertThrows(ConflictException.class, () -> service.addProfileToUser(profileId, userId));
        assertEquals("Perfil com o id " + profileId + " já está atribuído ao usuário " + userId, ex.getMessage());

        verify(profileRepository).existsByIdAndUsersId(profileId, userId);
        verify(profileRepository, never()).findById(any(UUID.class));
        verifyNoMoreInteractions(profileRepository);
        verifyNoInteractions(userRepository);
    }

    @Test
    void addProfileToUser_whenProfileNotFound_shouldThrowResourceNotFoundException() {
        UUID profileId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        when(profileRepository.existsByIdAndUsersId(profileId, userId)).thenReturn(false);
        when(profileRepository.findById(profileId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.addProfileToUser(profileId, userId));

        verify(profileRepository).existsByIdAndUsersId(profileId, userId);
        verify(profileRepository).findById(profileId);
        verifyNoMoreInteractions(profileRepository);
        verifyNoInteractions(userRepository);
    }

    @Test
    void addProfileToUser_whenUserNotFound_shouldThrowResourceNotFoundException() {
        UUID profileId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        Profile profile = mock(Profile.class);

        when(profileRepository.existsByIdAndUsersId(profileId, userId)).thenReturn(false);
        when(profileRepository.findById(profileId)).thenReturn(Optional.of(profile));
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.addProfileToUser(profileId, userId));

        verify(profileRepository).existsByIdAndUsersId(profileId, userId);
        verify(profileRepository).findById(profileId);
        verify(userRepository).findById(userId);
        verifyNoMoreInteractions(profileRepository);
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void addProfileToUser_whenValid_shouldAddProfileToUserSet() {
        UUID profileId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        Profile profile = mock(Profile.class);
        User user = new User();
        user.setProfiles(new java.util.HashSet<>());

        when(profileRepository.existsByIdAndUsersId(profileId, userId)).thenReturn(false);
        when(profileRepository.findById(profileId)).thenReturn(Optional.of(profile));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        assertDoesNotThrow(() -> service.addProfileToUser(profileId, userId));
        assertTrue(user.getProfiles().contains(profile));

        verify(profileRepository).existsByIdAndUsersId(profileId, userId);
        verify(profileRepository).findById(profileId);
        verify(userRepository).findById(userId);
        verifyNoMoreInteractions(profileRepository);
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void deleteProfileToUser_whenNotAssigned_shouldThrowResourceNotFoundException_withExactMessage() {
        UUID profileId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        when(profileRepository.existsByIdAndUsersId(profileId, userId)).thenReturn(false);

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> service.deleteProfileToUser(profileId, userId));
        assertEquals("Usuário " + userId + " não possui o perfil " + profileId, ex.getMessage());

        verify(profileRepository).existsByIdAndUsersId(profileId, userId);
        verify(profileRepository, never()).findById(any(UUID.class));
        verifyNoMoreInteractions(profileRepository);
        verifyNoInteractions(userRepository);
    }

    @Test
    void deleteProfileToUser_whenProfileNotFound_shouldThrowResourceNotFoundException() {
        UUID profileId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        when(profileRepository.existsByIdAndUsersId(profileId, userId)).thenReturn(true);
        when(profileRepository.findById(profileId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.deleteProfileToUser(profileId, userId));

        verify(profileRepository).existsByIdAndUsersId(profileId, userId);
        verify(profileRepository).findById(profileId);
        verifyNoMoreInteractions(profileRepository);
        verifyNoInteractions(userRepository);
    }

    @Test
    void deleteProfileToUser_whenUserNotFound_shouldThrowResourceNotFoundException() {
        UUID profileId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        Profile profile = mock(Profile.class);

        when(profileRepository.existsByIdAndUsersId(profileId, userId)).thenReturn(true);
        when(profileRepository.findById(profileId)).thenReturn(Optional.of(profile));
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.deleteProfileToUser(profileId, userId));

        verify(profileRepository).existsByIdAndUsersId(profileId, userId);
        verify(profileRepository).findById(profileId);
        verify(userRepository).findById(userId);
        verifyNoMoreInteractions(profileRepository);
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void deleteProfileToUser_whenValid_shouldRemoveProfileFromUserSet() {
        UUID profileId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        Profile profile = mock(Profile.class);
        User user = new User();
        user.setProfiles(new java.util.HashSet<>(Set.of(profile)));

        when(profileRepository.existsByIdAndUsersId(profileId, userId)).thenReturn(true);
        when(profileRepository.findById(profileId)).thenReturn(Optional.of(profile));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        assertDoesNotThrow(() -> service.deleteProfileToUser(profileId, userId));
        assertFalse(user.getProfiles().contains(profile));

        verify(profileRepository).existsByIdAndUsersId(profileId, userId);
        verify(profileRepository).findById(profileId);
        verify(userRepository).findById(userId);
        verifyNoMoreInteractions(profileRepository);
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void delete_whenNotFound_shouldThrowResourceNotFoundException_withExactMessage() {
        UUID id = UUID.randomUUID();
        when(profileRepository.findById(id)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> service.delete(id));
        assertEquals("Perfil com o id " + id + " não encontrado", ex.getMessage());

        verify(profileRepository).findById(id);
        verifyNoMoreInteractions(profileRepository);
        verifyNoInteractions(userRepository);
    }

    @Test
    void delete_whenExists_shouldDeleteEntity() {
        UUID id = UUID.randomUUID();
        Profile profile = mock(Profile.class);

        when(profileRepository.findById(id)).thenReturn(Optional.of(profile));

        assertDoesNotThrow(() -> service.delete(id));

        verify(profileRepository).findById(id);
        verify(profileRepository).delete(profile);
        verifyNoMoreInteractions(profileRepository);
        verifyNoInteractions(userRepository);
    }
}
