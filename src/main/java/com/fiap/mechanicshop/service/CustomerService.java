package com.fiap.mechanicshop.service;

import com.fiap.mechanicshop.domain.model.Customer;
import com.fiap.mechanicshop.dto.request.CustomerRequestDTO;
import com.fiap.mechanicshop.dto.response.CustomerResponseDTO;
import com.fiap.mechanicshop.exception.ConflictException;
import com.fiap.mechanicshop.exception.ResourceNotFoundException;
import com.fiap.mechanicshop.mapper.CustomerMapper;
import com.fiap.mechanicshop.repository.CustomerRepository;
import com.fiap.mechanicshop.security.user.CurrentUserProvider;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Customer application service.
 *
 * <p>Implements customer-related use cases such as retrieval, creation, update, and deletion.
 * DTO conversion is handled by {@link CustomerMapper}, and persistence operations are handled by
 * {@link CustomerRepository}.</p>
 *
 * <p>Key behaviors:
 * <ul>
 *   <li><b>Create:</b> associates the new {@link Customer} with the currently authenticated user obtained via
 *       {@link CurrentUserProvider}.</li>
 *   <li><b>Uniqueness:</b> enforces uniqueness for CPF/CNPJ and phone before persisting a new customer (and
 *       phone before updating) by using repository existence checks.</li>
 *   <li><b>Update:</b> loads the customer with relationships (user and vehicles) to preserve them when saving.</li>
 *   <li><b>Errors:</b> throws {@link ResourceNotFoundException} when a customer cannot be found and
 *       {@link ConflictException} when CPF/CNPJ or phone is already in use.</li>
 * </ul>
 * </p>
 *
 * <p><b>Note:</b> This class name is {@code CustomerService}, but it is a concrete {@link Service}
 * implementation (not an interface).</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerService {

    /**
     * Repository used to load and persist {@link Customer} entities.
     */
    private final CustomerRepository customerRepository;

    /**
     * Retrieves a customer by its identifier.
     *
     * @param id the customer identifier
     * @return the mapped {@link CustomerResponseDTO}
     * @throws ResourceNotFoundException if the customer does not exist
     */
    public CustomerResponseDTO findById(UUID id) {
        log.info("Finding customer by ID: {}", id);
        var customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", id));

        return CustomerMapper.toResponse(customer);
    }

    /**
     * Creates a new customer associated with the currently authenticated user.
     *
     * <p>This method validates CPF/CNPJ and phone uniqueness before persisting the new customer.</p>
     *
     * @param request the request payload containing customer data
     * @throws IllegalArgumentException if {@code request} is null (as enforced by the mapper)
     * @throws ConflictException if CPF/CNPJ or phone is already in use
     */
    @Transactional
    public void create(CustomerRequestDTO request) {
        log.info("Creating customer.");
        var user = CurrentUserProvider.getCurrentUserProvider();

        validateCpfCnpjUniqueness(request.cpfCnpj());
        validatePhoneUniqueness(request.phone());

        Customer customer = CustomerMapper.toEntity(request);
        customer.setUser(user);

        customerRepository.save(customer);
        log.info("Customer created successfully. ID: {}", customer.getId());
    }

    /**
     * Updates an existing customer by its identifier.
     *
     * <p>This method loads the current customer together with its related {@code user} and {@code vehicles}
     * to avoid losing existing relationships and audited fields when saving the updated entity.</p>
     *
     * @param id the customer identifier
     * @param request the request payload containing updated customer data
     * @throws ResourceNotFoundException if the customer does not exist
     * @throws IllegalArgumentException if {@code request} is null (as enforced by the mapper)
     * @throws ConflictException if the provided phone is already in use
     */
    @Transactional
    public void update(UUID id, CustomerRequestDTO request) {
        log.info("Updating customer ID: {}", id);
        var customer = customerRepository.findByIdWithUserAndVehicles(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", id));

        validatePhoneUniqueness(request.phone());

        var model = CustomerMapper.updateEntityFromDTO(customer, request);

        customerRepository.save(model);
        log.info("Customer updated successfully. ID: {}", id);
    }

    /**
     * Deletes a customer by its identifier.
     *
     * @param id the customer identifier
     * @throws ResourceNotFoundException if the customer does not exist
     */
    @Transactional
    public void delete(UUID id) {
        log.info("Deleting customer ID: {}", id);
        var customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", id));

        customerRepository.delete(customer);
        log.info("Customer deleted successfully. ID: {}", id);
    }

    /**
     * Validates that the given phone number is not already assigned to another customer.
     *
     * @param phone the phone number to validate
     * @throws ConflictException if a customer already exists with the given phone number
     */
    private void validatePhoneUniqueness(String phone) {
        if (customerRepository.existsByPhone(phone)) {
            throw new ConflictException("Customer", "phone", phone);
        }
    }

    /**
     * Validates that the given CPF/CNPJ is not already assigned to another customer.
     *
     * @param cpfCnpj the CPF/CNPJ to validate
     * @throws ConflictException if a customer already exists with the given CPF/CNPJ
     */
    private void validateCpfCnpjUniqueness(String cpfCnpj) {
        if (customerRepository.existsByCpfCnpj(cpfCnpj)) {
            throw new ConflictException("Customer", "CPF/CNPJ", cpfCnpj);
        }
    }
}
