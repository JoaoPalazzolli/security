package com.fiap.mechanicshop.controller;

import com.fiap.mechanicshop.dto.request.CustomerRequestDTO;
import com.fiap.mechanicshop.dto.response.CustomerResponseDTO;
import com.fiap.mechanicshop.service.CustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for CustomerControllerImpl.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@DisplayName("CustomerControllerImpl Tests")
@ExtendWith(MockitoExtension.class)
class CustomerControllerTest {

    @Mock
    private CustomerService customerService;

    private CustomerController controller;

    @BeforeEach
    void setUp() {
        controller = new CustomerController(customerService);
    }

    @Test
    void findById_shouldDelegateToServiceAndReturnOk() {
        UUID id = UUID.randomUUID();
        CustomerResponseDTO expected = mock(CustomerResponseDTO.class);

        when(customerService.findById(id)).thenReturn(expected);

        ResponseEntity<CustomerResponseDTO> response = controller.findById(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertSame(expected, response.getBody());

        verify(customerService).findById(id);
        verifyNoMoreInteractions(customerService);
    }

    @Test
    void create_shouldDelegateToServiceAndReturnNoContent() {
        CustomerRequestDTO request = mock(CustomerRequestDTO.class);

        // método void
        doNothing().when(customerService).create(request);

        ResponseEntity<Void> response = controller.create(request);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());

        verify(customerService).create(request);
        verifyNoMoreInteractions(customerService);
    }

    @Test
    void update_shouldDelegateToServiceAndReturnNoContent() {
        UUID id = UUID.randomUUID();
        CustomerRequestDTO request = mock(CustomerRequestDTO.class);

        doNothing().when(customerService).update(id, request);

        ResponseEntity<Void> response = controller.update(id, request);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());

        verify(customerService).update(id, request);
        verifyNoMoreInteractions(customerService);
    }

    @Test
    void delete_shouldDelegateToServiceAndReturnNoContent() {
        UUID id = UUID.randomUUID();

        doNothing().when(customerService).delete(id);

        ResponseEntity<Void> response = controller.delete(id);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());

        verify(customerService).delete(id);
        verifyNoMoreInteractions(customerService);
    }
}
