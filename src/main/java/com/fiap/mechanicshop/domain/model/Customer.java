package com.fiap.mechanicshop.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Represents a customer in the mechanic shop domain.
 *
 * <p>A customer can be either an individual (CPF) or a company (CNPJ) and is uniquely identified by
 * {@code cpfCnpj} and {@code phone}. A customer is also linked to exactly one {@link User} account,
 * allowing authentication/authorization integration.</p>
 *
 * <p>Relationships:
 * <ul>
 *   <li><b>1:1</b> with {@link User} (required, unique)</li>
 *   <li><b>1:N</b> with {@link Vehicle} (owned vehicles)</li>
 * </ul>
 * </p>
 *
 * <p>Auditing fields ({@code createdAt}, {@code updatedAt}) are set automatically using JPA lifecycle callbacks.</p>
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@Entity
@Data
@Table(name = "customer", uniqueConstraints = {
        @UniqueConstraint(name = "uk_customer_cpf_cnpj", columnNames = "cpf_cnpj"),
        @UniqueConstraint(name = "uk_customer_phone", columnNames = "phone")
})
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer {

    /**
     * Unique identifier for the customer.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    /**
     * Customer full name (individual) or legal/trade name (company).
     */
    @Column(name = "name", nullable = false, length = 200)
    private String name;

    /**
     * CPF (individual) or CNPJ (company).
     *
     * <p>Must be unique across all customers.</p>
     */
    @Column(name = "cpf_cnpj", nullable = false, unique = true, length = 14)
    private String cpfCnpj;

    /**
     * Primary contact phone number.
     *
     * <p>Must be unique across all customers.</p>
     */
    @Column(name = "phone", nullable = false, unique = true, length = 11)
    private String phone;

    /**
     * Timestamp when the customer record was created.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    /**
     * Timestamp when the customer record was last updated.
     */
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    /**
     * User account associated with this customer.
     *
     * <p>This relationship is required and unique (a user can belong to at most one customer).</p>
     */
    @OneToOne(fetch = FetchType.LAZY, optional = false, cascade = CascadeType.ALL)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            unique = true,
            foreignKey = @ForeignKey(name = "fk_customer_user")
    )
    private User user;

    /**
     * Vehicles owned by this customer.
     *
     * <p>Vehicles are persisted/removed together with the customer (cascade + orphan removal).</p>
     */
    @OneToMany(mappedBy = "customer", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Vehicle> vehicles = new ArrayList<>();

    /**
     * JPA lifecycle callback invoked before the entity is persisted.
     *
     * <p>Initializes {@code createdAt} and {@code updatedAt} timestamps.</p>
     */
    @PrePersist
    protected void onCreate() {
        createdAt = OffsetDateTime.now();
        updatedAt = OffsetDateTime.now();
    }

    /**
     * JPA lifecycle callback invoked before the entity is updated.
     *
     * <p>Refreshes the {@code updatedAt} timestamp.</p>
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
