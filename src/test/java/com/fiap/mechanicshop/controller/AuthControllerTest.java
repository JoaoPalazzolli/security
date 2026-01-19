package com.fiap.mechanicshop.controller;

import com.fiap.mechanicshop.dto.request.auth.LoginRequestDTO;
import com.fiap.mechanicshop.dto.request.auth.RegisterRequestDTO;
import com.fiap.mechanicshop.dto.response.TokenResponseDTO;
import com.fiap.mechanicshop.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AuthControllerImpl.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@DisplayName("AuthControllerImpl Tests")
@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    private AuthController controller;

    @BeforeEach
    void setUp() {
        controller = new AuthController(authService);
    }

    @Test
    void signin_shouldReturnOkWithBodyAndDelegateToService() {
        LoginRequestDTO request = mock(LoginRequestDTO.class);
        TokenResponseDTO tokenResponseDTO = mock(TokenResponseDTO.class);

        when(authService.signin(request)).thenReturn(tokenResponseDTO);

        ResponseEntity<TokenResponseDTO> response = controller.signin(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(tokenResponseDTO, response.getBody());

        verify(authService).signin(request);
        verifyNoMoreInteractions(authService);
    }

    @Test
    void signup_shouldReturnCreatedWithBodyAndDelegateToService() {
        RegisterRequestDTO request = mock(RegisterRequestDTO.class);
        TokenResponseDTO tokenResponseDTO = mock(TokenResponseDTO.class);

        when(authService.signup(request)).thenReturn(tokenResponseDTO);

        ResponseEntity<TokenResponseDTO> response = controller.signup(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSame(tokenResponseDTO, response.getBody());

        verify(authService).signup(request);
        verifyNoMoreInteractions(authService);
    }

    @Test
    void refreshToken_shouldReturnOkWithBodyAndDelegateToService() {
        String refreshToken = "refresh-token";
        TokenResponseDTO tokenResponseDTO = mock(TokenResponseDTO.class);

        when(authService.refreshToken(refreshToken)).thenReturn(tokenResponseDTO);

        ResponseEntity<TokenResponseDTO> response = controller.refreshToken(refreshToken);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(tokenResponseDTO, response.getBody());

        verify(authService).refreshToken(refreshToken);
        verifyNoMoreInteractions(authService);
    }
}
