-- =====================================================
-- Flyway Migration V1: Initial Schema
-- Database: PostgreSQL
-- Author: Mechanic Shop Team
-- Description: Creates all tables, constraints, and indexes
--              for the mechanic shop management system
-- =====================================================

-- =====================================================
-- USER MANAGEMENT AND SECURITY
-- =====================================================

-- User table: system users with authentication credentials
-- Note: Using quoted identifier "user" as it's a reserved word in PostgreSQL
CREATE TABLE "user" (
                        id                  UUID PRIMARY KEY,
                        name                VARCHAR(200) NOT NULL,
                        document_number     VARCHAR(50) NOT NULL,
                        password_hash       VARCHAR(255) NOT NULL,
                        active              BOOLEAN NOT NULL DEFAULT true,
                        created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        updated_at          TIMESTAMP WITH TIME ZONE,
                        CONSTRAINT uk_user_document_number UNIQUE (document_number)
);

-- Profile table: defines user roles/profiles
CREATE TABLE profile (
                         id              UUID PRIMARY KEY,
                         name            VARCHAR(100) NOT NULL,
                         CONSTRAINT uk_profile_name UNIQUE (name)
);

-- Access profile table: granular permissions for each profile
-- Uses shared primary key with profile (1:1 relationship)
CREATE TABLE access_profile (
                                profile_id      UUID PRIMARY KEY,
                                menu            BOOLEAN NOT NULL DEFAULT false,
                                vehicle         BOOLEAN NOT NULL DEFAULT false,
                                "user"          BOOLEAN NOT NULL DEFAULT false,
                                vehicle_part    BOOLEAN NOT NULL DEFAULT false,
                                "order"         BOOLEAN NOT NULL DEFAULT false,
                                service_order   BOOLEAN NOT NULL DEFAULT false,
                                customer        BOOLEAN NOT NULL DEFAULT false,
                                CONSTRAINT fk_access_profile_profile FOREIGN KEY (profile_id)
                                    REFERENCES profile(id) ON DELETE CASCADE
);

-- User-Profile junction table: many-to-many relationship
CREATE TABLE user_profile (
                              user_id         UUID NOT NULL,
                              profile_id      UUID NOT NULL,
                              PRIMARY KEY (user_id, profile_id),
                              CONSTRAINT fk_user_profile_user FOREIGN KEY (user_id)
                                  REFERENCES "user"(id) ON DELETE CASCADE,
                              CONSTRAINT fk_user_profile_profile FOREIGN KEY (profile_id)
                                  REFERENCES profile(id) ON DELETE CASCADE
);

-- Refresh token table: manages JWT refresh tokens for authentication
CREATE TABLE refresh_token (
                               id              UUID PRIMARY KEY,
                               user_id         UUID NOT NULL,
                               token           VARCHAR(500) NOT NULL,
                               expires_at      TIMESTAMP WITH TIME ZONE NOT NULL,
                               revoked         BOOLEAN NOT NULL DEFAULT false,
                               created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               updated_at      TIMESTAMP WITH TIME ZONE,
                               CONSTRAINT uk_refresh_token_token UNIQUE (token),
                               CONSTRAINT fk_refresh_token_user FOREIGN KEY (user_id)
                                   REFERENCES "user"(id) ON DELETE CASCADE
);

-- =====================================================
-- CUSTOMER AND VEHICLE MANAGEMENT
-- =====================================================

-- Customer table: stores customer information (individuals and companies)
CREATE TABLE customer (
                          id              UUID PRIMARY KEY,
                          user_id         UUID NOT NULL,
                          name            VARCHAR(200) NOT NULL,
                          cpf_cnpj        VARCHAR(20) NOT NULL,
                          phone           VARCHAR(20) NOT NULL,
                          created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at      TIMESTAMP WITH TIME ZONE,
                          CONSTRAINT uk_customer_cpf_cnpj UNIQUE (cpf_cnpj),
                          CONSTRAINT uk_customer_phone UNIQUE (phone),
                          CONSTRAINT uk_customer_user_id UNIQUE (user_id),
                          CONSTRAINT fk_customer_user FOREIGN KEY (user_id) REFERENCES "user"(id)
);

-- Vehicle table: stores vehicle information owned by customers
CREATE TABLE vehicle (
                         id              UUID PRIMARY KEY,
                         customer_id     UUID NOT NULL,
                         plate           VARCHAR(10) NOT NULL,
                         brand           VARCHAR(100) NOT NULL,
                         model           VARCHAR(100) NOT NULL,
                         "year"          SMALLINT NOT NULL,
                         created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         updated_at      TIMESTAMP WITH TIME ZONE,
                         CONSTRAINT uk_vehicle_plate UNIQUE (plate),
                         CONSTRAINT fk_vehicle_customer FOREIGN KEY (customer_id)
                             REFERENCES customer(id) ON DELETE CASCADE
);

-- =====================================================
-- SERVICE AND PARTS CATALOG
-- =====================================================

-- Service table: defines available services with base pricing
CREATE TABLE service (
                         id              UUID PRIMARY KEY,
                         name            VARCHAR(200) NOT NULL,
                         base_value      DECIMAL(10,2) NOT NULL
);

-- Vehicle part table: inventory of parts with stock tracking
CREATE TABLE vehicle_part (
                              id              UUID PRIMARY KEY,
                              name            VARCHAR(200) NOT NULL,
                              stock_quantity  INTEGER NOT NULL DEFAULT 0,
                              base_value      DECIMAL(10,2) NOT NULL,
                              CONSTRAINT chk_vehicle_part_stock CHECK (stock_quantity >= 0)
);

-- =====================================================
-- ORDER MANAGEMENT
-- =====================================================

-- Order table: service orders for vehicles
-- Note: Using quoted identifier "order" as it's a reserved word in PostgreSQL
CREATE TABLE "order" (
                         id                      UUID PRIMARY KEY,
                         vehicle_id              UUID NOT NULL,
                         details                 TEXT,
                         status                  VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                         total_value             DECIMAL(10,2) NOT NULL DEFAULT 0,
                         payment_status          VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                         estimated_delivery_date TIMESTAMP WITH TIME ZONE,
                         created_at              TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         created_by              UUID,
                         updated_at              TIMESTAMP WITH TIME ZONE,
                         last_modified_by        UUID,
                         CONSTRAINT fk_order_vehicle FOREIGN KEY (vehicle_id)
                             REFERENCES vehicle(id) ON DELETE RESTRICT,
                         CONSTRAINT fk_order_created_by FOREIGN KEY (created_by)
                             REFERENCES "user"(id) ON DELETE SET NULL,
                         CONSTRAINT fk_order_last_modified_by FOREIGN KEY (last_modified_by)
                             REFERENCES "user"(id) ON DELETE SET NULL,
                         CONSTRAINT chk_order_status CHECK (status IN ('PENDING', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED', 'ON_HOLD')),
                         CONSTRAINT chk_payment_status CHECK (payment_status IN ('PENDING', 'PARTIAL', 'PAID', 'REFUNDED', 'OVERDUE'))
);

-- Order-Service junction table: services included in orders with quantity and pricing
CREATE TABLE order_service (
                               order_id        UUID NOT NULL,
                               service_id      UUID NOT NULL,
                               quantity        INTEGER NOT NULL DEFAULT 1,
                               "value"         DECIMAL(10,2) NOT NULL,
                               PRIMARY KEY (order_id, service_id),
                               CONSTRAINT fk_order_service_order FOREIGN KEY (order_id)
                                   REFERENCES "order"(id) ON DELETE CASCADE,
                               CONSTRAINT fk_order_service_service FOREIGN KEY (service_id)
                                   REFERENCES service(id) ON DELETE RESTRICT,
                               CONSTRAINT chk_order_service_quantity CHECK (quantity > 0),
                               CONSTRAINT chk_order_service_value CHECK ("value" >= 0)
);

-- Order-Vehicle Part junction table: parts used in orders with quantity and pricing
CREATE TABLE order_vehicle_part (
                                    order_id        UUID NOT NULL,
                                    vehicle_part_id UUID NOT NULL,
                                    quantity        INTEGER NOT NULL DEFAULT 1,
                                    "value"         DECIMAL(10,2) NOT NULL,
                                    PRIMARY KEY (order_id, vehicle_part_id),
                                    CONSTRAINT fk_order_vehicle_part_order FOREIGN KEY (order_id)
                                        REFERENCES "order"(id) ON DELETE CASCADE,
                                    CONSTRAINT fk_order_vehicle_part_vehicle_part FOREIGN KEY (vehicle_part_id)
                                        REFERENCES vehicle_part(id) ON DELETE RESTRICT,
                                    CONSTRAINT chk_order_vehicle_part_quantity CHECK (quantity > 0),
                                    CONSTRAINT chk_order_vehicle_part_value CHECK ("value" >= 0)
);

-- Order payment table: tracks payments made for orders
CREATE TABLE order_payment (
                               id              UUID PRIMARY KEY,
                               order_id        UUID NOT NULL,
                               "value"         DECIMAL(10,2) NOT NULL,
                               payment_date    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               updated_at      TIMESTAMP WITH TIME ZONE,
                               CONSTRAINT fk_order_payment_order FOREIGN KEY (order_id)
                                   REFERENCES "order"(id) ON DELETE CASCADE,
                               CONSTRAINT chk_order_payment_value CHECK ("value" > 0)
);

-- =====================================================
-- INDEXES FOR PERFORMANCE OPTIMIZATION
-- =====================================================

-- Vehicle indexes
CREATE INDEX idx_vehicle_customer_id ON vehicle(customer_id);

-- User indexes
CREATE INDEX idx_user_active ON "user"(active);

-- Refresh token indexes
CREATE INDEX idx_refresh_token_user_id ON refresh_token(user_id);
CREATE INDEX idx_refresh_token_expires_at ON refresh_token(expires_at);

-- Order indexes
CREATE INDEX idx_order_vehicle_id ON "order"(vehicle_id);
CREATE INDEX idx_order_status ON "order"(status);
CREATE INDEX idx_order_payment_status ON "order"(payment_status);
CREATE INDEX idx_order_created_by ON "order"(created_by);
CREATE INDEX idx_order_created_at ON "order"(created_at);
CREATE INDEX idx_order_estimated_delivery_date ON "order"(estimated_delivery_date);

-- Order service indexes
CREATE INDEX idx_order_service_order_id ON order_service(order_id);
CREATE INDEX idx_order_service_service_id ON order_service(service_id);

-- Order vehicle part indexes
CREATE INDEX idx_order_vehicle_part_order_id ON order_vehicle_part(order_id);
CREATE INDEX idx_order_vehicle_part_vehicle_part_id ON order_vehicle_part(vehicle_part_id);

-- Order payment indexes
CREATE INDEX idx_order_payment_order_id ON order_payment(order_id);
CREATE INDEX idx_order_payment_payment_date ON order_payment(payment_date);

-- User profile indexes
CREATE INDEX idx_user_profile_user_id ON user_profile(user_id);
CREATE INDEX idx_user_profile_profile_id ON user_profile(profile_id);

-- =====================================================
-- COMMENTS FOR DOCUMENTATION
-- =====================================================

COMMENT ON TABLE customer IS 'Stores customer information for both individuals (CPF) and companies (CNPJ)';
COMMENT ON TABLE vehicle IS 'Vehicles registered in the system, owned by customers';
COMMENT ON TABLE service IS 'Catalog of available services with base pricing';
COMMENT ON TABLE vehicle_part IS 'Inventory of vehicle parts with stock management';
COMMENT ON TABLE "user" IS 'System users with authentication credentials';
COMMENT ON TABLE profile IS 'User roles/profiles for authorization';
COMMENT ON TABLE access_profile IS 'Granular permission settings for each profile';
COMMENT ON TABLE user_profile IS 'Many-to-many relationship between users and profiles';
COMMENT ON TABLE refresh_token IS 'JWT refresh tokens for maintaining user sessions';
COMMENT ON TABLE "order" IS 'Service orders for vehicle maintenance and repairs';
COMMENT ON TABLE order_service IS 'Services included in each order with quantity and pricing';
COMMENT ON TABLE order_vehicle_part IS 'Parts used in each order with quantity and pricing';
COMMENT ON TABLE order_payment IS 'Payment transactions for orders';

-- =====================================================
-- END OF MIGRATION
-- =====================================================
