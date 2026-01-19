package com.fiap.mechanicshop.mapper;

import com.fiap.mechanicshop.domain.model.Customer;
import com.fiap.mechanicshop.dto.request.CustomerRequestDTO;
import com.fiap.mechanicshop.dto.response.CustomerResponseDTO;

/**
 * Mapper utility for converting between {@link Customer} domain models and customer DTOs.
 *
 * <p>This class provides static mapping methods to:
 * <ul>
 *   <li>Convert a {@link Customer} entity into a {@link CustomerResponseDTO} DTO</li>
 *   <li>Convert a {@link CustomerRequestDTO} DTO into a {@link Customer} entity</li>
 * </ul>
 * </p>
 *
 * <p><b>Validation:</b> Mapping methods throw {@link IllegalArgumentException} when the input is {@code null}.</p>
 */
public class CustomerMapper {

    /**
     * Converts a {@link Customer} entity into a {@link CustomerResponseDTO} DTO.
     *
     * @param customer the customer entity to convert
     * @return the mapped {@link CustomerResponseDTO}
     * @throws IllegalArgumentException if {@code customer} is null
     */
    public static CustomerResponseDTO toResponse(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer can not be null");
        }

        return new CustomerResponseDTO(
                customer.getId(),
                customer.getName(),
                customer.getCpfCnpj(),
                customer.getPhone()
        );
    }

    /**
     * Converts a {@link CustomerRequestDTO} DTO into a {@link Customer} entity.
     *
     * <p>Note: relationship fields (e.g., {@code user}, {@code vehicles}) and audit fields are not
     * populated here and are expected to be handled by the service layer and/or JPA callbacks.</p>
     *
     * @param request the request payload to convert
     * @return a new {@link Customer} entity populated with request data
     * @throws IllegalArgumentException if {@code request} is null
     */
    public static Customer toEntity(CustomerRequestDTO request) {
        if (request == null) {
            throw new IllegalArgumentException("CustomerRequest can not be null");
        }

        Customer customer = new Customer();
        customer.setName(request.name());
        customer.setPhone(request.phone());
        customer.setCpfCnpj(request.cpfCnpj());

        return customer;
    }

    public static Customer updateEntityFromDTO(Customer customer, CustomerRequestDTO dto) {
        var entity = toEntity(dto);
        entity.setId(customer.getId());
        entity.setCreatedAt(customer.getCreatedAt());
        entity.setUser(customer.getUser());
        entity.setVehicles(customer.getVehicles());

        return entity;
    }
}
