package com.fiap.mechanicshop.service;

import com.fiap.mechanicshop.domain.model.Profile;
import com.fiap.mechanicshop.domain.model.User;
import com.fiap.mechanicshop.domain.model.enums.UserRole;
import com.fiap.mechanicshop.dto.request.auth.LoginRequestDTO;
import com.fiap.mechanicshop.dto.request.auth.RegisterRequestDTO;
import com.fiap.mechanicshop.dto.response.TokenResponseDTO;
import com.fiap.mechanicshop.repository.ProfileRepository;
import com.fiap.mechanicshop.repository.UserRepository;
import com.fiap.mechanicshop.security.jwt.JwtService;
import com.fiap.mechanicshop.security.refresh.RefreshTokenService;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AuthService.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@DisplayName("AuthService Tests")
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProfileRepository profileRepository;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private RefreshTokenService refreshTokenService;

    private AuthService service;

    @BeforeEach
    void setUp() {
        service = new AuthService(
                jwtService,
                userRepository,
                profileRepository,
                authenticationManager,
                passwordEncoder,
                refreshTokenService
        );
    }

    @Test
    void signin_whenCredentialsValid_shouldAuthenticateAndReturnTokenProvider() {
        LoginRequestDTO request = mock(LoginRequestDTO.class);
        when(request.documentNumber()).thenReturn("12345678900");
        when(request.password()).thenReturn("pass123");

        Authentication authentication = mock(Authentication.class);
        User principal = new User();
        when(authentication.getPrincipal()).thenReturn(principal);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);

        TokenResponseDTO tokenResponseDTO = mock(TokenResponseDTO.class);
        when(jwtService.createToken(principal)).thenReturn(tokenResponseDTO);

        TokenResponseDTO result = service.signin(request);

        assertSame(tokenResponseDTO, result);

        ArgumentCaptor<UsernamePasswordAuthenticationToken> captor =
                ArgumentCaptor.forClass(UsernamePasswordAuthenticationToken.class);

        verify(authenticationManager).authenticate(captor.capture());
        UsernamePasswordAuthenticationToken authToken = captor.getValue();
        assertEquals("12345678900", authToken.getPrincipal());
        assertEquals("pass123", authToken.getCredentials());

        verify(authentication).getPrincipal();
        verify(jwtService).createToken(principal);

        verifyNoMoreInteractions(authenticationManager, jwtService, authentication);
        verifyNoInteractions(userRepository, profileRepository, passwordEncoder, refreshTokenService);
    }

    @Test
    void signin_whenBadCredentials_shouldThrowBadCredentialsExceptionWithMessage() {
        LoginRequestDTO request = mock(LoginRequestDTO.class);
        when(request.documentNumber()).thenReturn("12345678900");
        when(request.password()).thenReturn("wrong");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("whatever"));

        BadCredentialsException ex = assertThrows(BadCredentialsException.class, () -> service.signin(request));
        assertEquals("Número do documento/senha inválidos!", ex.getMessage());

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verifyNoMoreInteractions(authenticationManager);
        verifyNoInteractions(jwtService, userRepository, profileRepository, passwordEncoder, refreshTokenService);
    }

    @Test
    void signup_shouldResolveProfilesEncodePasswordSaveUserAndReturnTokenProvider() {
        RegisterRequestDTO request = mock(RegisterRequestDTO.class);
        when(request.name()).thenReturn("Ari");
        when(request.documentNumber()).thenReturn("12345678900");
        when(request.password()).thenReturn("pass123");

        Set<UserRole> roles = Set.of(UserRole.ADMINISTRATOR);
        doReturn(roles).when(request).userRole();

        // Avoid Set.of(...) duplicate element issues for JPA entities with null id/equals
        Profile profile1 = new Profile();
        profile1.setId(UUID.randomUUID());

        Profile profile2 = new Profile();
        profile2.setId(UUID.randomUUID());

        Set<Profile> profiles = new HashSet<>();
        profiles.add(profile1);
        profiles.add(profile2);

        when(profileRepository.findByNameIn(roles)).thenReturn(profiles);
        when(passwordEncoder.encode("pass123")).thenReturn("hashed");

        TokenResponseDTO tokenResponseDTO = mock(TokenResponseDTO.class);
        when(jwtService.createToken(any(User.class))).thenReturn(tokenResponseDTO);

        TokenResponseDTO result = service.signup(request);

        assertSame(tokenResponseDTO, result);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User saved = userCaptor.getValue();
        assertNotNull(saved);
        assertEquals("Ari", saved.getName());
        assertEquals("12345678900", saved.getDocumentNumber());
        assertEquals("hashed", saved.getPasswordHash());
        assertTrue(saved.getActive());
        assertTrue(saved.getProfiles().containsAll(profiles));

        verify(profileRepository).findByNameIn(roles);
        verify(passwordEncoder).encode("pass123");
        verify(jwtService).createToken(saved);

        verifyNoInteractions(authenticationManager, refreshTokenService);
        verifyNoMoreInteractions(profileRepository, passwordEncoder, userRepository, jwtService);
    }

    @Test
    void refreshToken_shouldRotateAndReturnTokenProvider() {
        String refreshToken = "refresh-raw-token";

        User user = new User();
        TokenResponseDTO tokenResponseDTO = mock(TokenResponseDTO.class);

        when(refreshTokenService.rotate(refreshToken)).thenReturn(user);
        when(jwtService.createToken(user)).thenReturn(tokenResponseDTO);

        TokenResponseDTO result = service.refreshToken(refreshToken);

        assertSame(tokenResponseDTO, result);

        verify(refreshTokenService).rotate(refreshToken);
        verify(jwtService).createToken(user);

        verifyNoMoreInteractions(refreshTokenService, jwtService);
        verifyNoInteractions(authenticationManager, userRepository, profileRepository, passwordEncoder);
    }

    @Test
    void refreshToken_whenRotateThrowsJwtException_shouldPropagate() {
        String refreshToken = "invalid-refresh";
        when(refreshTokenService.rotate(refreshToken)).thenThrow(new JwtException("Invalid refresh token"));

        assertThrows(JwtException.class, () -> service.refreshToken(refreshToken));

        verify(refreshTokenService).rotate(refreshToken);
        verifyNoMoreInteractions(refreshTokenService);
        verifyNoInteractions(jwtService, authenticationManager, userRepository, profileRepository, passwordEncoder);
    }
}
