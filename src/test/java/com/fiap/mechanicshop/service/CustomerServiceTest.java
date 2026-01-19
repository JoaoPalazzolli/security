package com.fiap.mechanicshop.service;

import com.fiap.mechanicshop.domain.model.Customer;
import com.fiap.mechanicshop.domain.model.User;
import com.fiap.mechanicshop.dto.request.CustomerRequestDTO;
import com.fiap.mechanicshop.exception.ConflictException;
import com.fiap.mechanicshop.exception.ResourceNotFoundException;
import com.fiap.mechanicshop.mapper.CustomerMapper;
import com.fiap.mechanicshop.repository.CustomerRepository;
import com.fiap.mechanicshop.security.user.CurrentUserProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("CustomerService Tests")
@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    private CustomerService service;

    @BeforeEach
    void setUp() {
        service = new CustomerService(customerRepository);
    }

    @Test
    void create_whenCpfCnpjAlreadyExists_shouldThrowConflictException_andNotSave() {
        CustomerRequestDTO request = mock(CustomerRequestDTO.class);
        when(request.cpfCnpj()).thenReturn("12345678900");

        when(customerRepository.existsByCpfCnpj("12345678900")).thenReturn(true);

        try (MockedStatic<CurrentUserProvider> currentUserMock = mockStatic(CurrentUserProvider.class)) {
            currentUserMock.when(CurrentUserProvider::getCurrentUserProvider).thenReturn(new User());

            assertThrows(ConflictException.class, () -> service.create(request));

            verify(customerRepository).existsByCpfCnpj("12345678900");
            verify(customerRepository, never()).existsByPhone(anyString());
            verify(customerRepository, never()).save(any(Customer.class));

            // garante que nem tentou acessar o phone
            verify(request, never()).phone();

            verifyNoMoreInteractions(customerRepository);
        }
    }

    @Test
    void create_whenPhoneAlreadyExists_shouldThrowConflictException_andNotSave() {
        CustomerRequestDTO request = mock(CustomerRequestDTO.class);
        when(request.cpfCnpj()).thenReturn("12345678900");
        when(request.phone()).thenReturn("11999999999");

        when(customerRepository.existsByCpfCnpj("12345678900")).thenReturn(false);
        when(customerRepository.existsByPhone("11999999999")).thenReturn(true);

        try (MockedStatic<CurrentUserProvider> currentUserMock = mockStatic(CurrentUserProvider.class)) {
            currentUserMock.when(CurrentUserProvider::getCurrentUserProvider).thenReturn(new User());

            assertThrows(ConflictException.class, () -> service.create(request));

            verify(customerRepository).existsByCpfCnpj("12345678900");
            verify(customerRepository).existsByPhone("11999999999");
            verify(customerRepository, never()).save(any(Customer.class));
            verifyNoMoreInteractions(customerRepository);
        }
    }

    @Test
    void create_whenValid_shouldSaveCustomerWithCurrentUser() {
        CustomerRequestDTO request = mock(CustomerRequestDTO.class);
        when(request.cpfCnpj()).thenReturn("12345678900");
        when(request.phone()).thenReturn("11999999999");

        when(customerRepository.existsByCpfCnpj("12345678900")).thenReturn(false);
        when(customerRepository.existsByPhone("11999999999")).thenReturn(false);

        User currentUser = new User();
        Customer entity = new Customer();

        try (MockedStatic<CurrentUserProvider> currentUserMock = mockStatic(CurrentUserProvider.class);
             MockedStatic<CustomerMapper> mapperMock = mockStatic(CustomerMapper.class)) {

            currentUserMock.when(CurrentUserProvider::getCurrentUserProvider).thenReturn(currentUser);
            mapperMock.when(() -> CustomerMapper.toEntity(request)).thenReturn(entity);

            assertDoesNotThrow(() -> service.create(request));

            assertSame(currentUser, entity.getUser());

            verify(customerRepository).existsByCpfCnpj("12345678900");
            verify(customerRepository).existsByPhone("11999999999");
            verify(customerRepository).save(entity);
            verifyNoMoreInteractions(customerRepository);

            mapperMock.verify(() -> CustomerMapper.toEntity(request));
            mapperMock.verifyNoMoreInteractions();
        }
    }

    @Test
    void findById_whenNotFound_shouldThrowResourceNotFoundException() {
        UUID id = UUID.randomUUID();
        when(customerRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(id));

        verify(customerRepository).findById(id);
        verifyNoMoreInteractions(customerRepository);
    }
}
