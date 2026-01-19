-- =====================================================
-- Sample Data for Development and Testing
-- Database: PostgreSQL
-- Author: Mechanic Shop Team
-- Description: Inserts sample data for all entities
-- =====================================================

-- =====================================================
-- USERS
-- Note: Passwords are 'password123' hashed with BCrypt
-- =====================================================

INSERT INTO "user" (id, name, document_number, password_hash, active, created_at, updated_at) VALUES
                                                                                                  ('c1111111-1111-1111-1111-111111111111', 'Admin User', 'ADM001', '$2a$10$N9qo8uLOickgx2ZMRZoMye3pYmZt9BZCRHHQKvIJz3BkDdZHRZ8jO', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                                                                                                  ('c2222222-2222-2222-2222-222222222222', 'Carlos Mechanic', 'MEC001', '$2a$10$N9qo8uLOickgx2ZMRZoMye3pYmZt9BZCRHHQKvIJz3BkDdZHRZ8jO', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                                                                                                  ('c3333333-3333-3333-3333-333333333333', 'Ana Receptionist', 'REC001', '$2a$10$N9qo8uLOickgx2ZMRZoMye3pYmZt9BZCRHHQKvIJz3BkDdZHRZ8jO', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                                                                                                  ('c4444444-4444-4444-4444-444444444444', 'Pedro Mechanic', 'MEC002', '$2a$10$N9qo8uLOickgx2ZMRZoMye3pYmZt9BZCRHHQKvIJz3BkDdZHRZ8jO', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                                                                                                  ('d5555555-5555-5555-5555-555555555555', 'João Silva', '12345678901', '$2a$10$N9qo8uLOickgx2ZMRZoMye3pYmZt9BZCRHHQKvIJz3BkDdZHRZ8jO', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                                                                                                  ('e6666666-6666-6666-6666-666666666666', 'Maria Santos', '23456789012', '$2a$10$N9qo8uLOickgx2ZMRZoMye3pYmZt9BZCRHHQKvIJz3BkDdZHRZ8jO', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                                                                                                  ('f7777777-7777-7777-7777-777777777777', 'Auto Center Ltda', '12345678000190', '$2a$10$N9qo8uLOickgx2ZMRZoMye3pYmZt9BZCRHHQKvIJz3BkDdZHRZ8jO', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- =====================================================
-- PROFILES AND ACCESS
-- =====================================================

INSERT INTO profile (id, name) VALUES
                                   ('b1111111-1111-1111-1111-111111111111', 'ADMINISTRATOR'),
                                   ('b2222222-2222-2222-2222-222222222222', 'MECHANIC'),
                                   ('b3333333-3333-3333-3333-333333333333', 'RECEPTIONIST'),
                                   ('b4444444-4444-4444-4444-444444444444', 'CUSTOMER');

-- Administrator has full access
INSERT INTO access_profile (profile_id, menu, vehicle, "user", vehicle_part, "order", service_order, customer) VALUES
                                                                                                                   ('b1111111-1111-1111-1111-111111111111', true, true, true, true, true, true, true),
                                                                                                                   ('b2222222-2222-2222-2222-222222222222', true, true, false, true, true, true, false),
                                                                                                                   ('b3333333-3333-3333-3333-333333333333', true, true, false, true, true, true, false),
                                                                                                                   ('b4444444-4444-4444-4444-444444444444', true, true, false, false, false, false, true);

-- =====================================================
-- USER-PROFILE ASSOCIATIONS
-- =====================================================

INSERT INTO user_profile (user_id, profile_id) VALUES
                                                   ('c1111111-1111-1111-1111-111111111111', 'b1111111-1111-1111-1111-111111111111'), -- Admin User -> Administrator
                                                   ('c2222222-2222-2222-2222-222222222222', 'b2222222-2222-2222-2222-222222222222'), -- Carlos -> Mechanic
                                                   ('c3333333-3333-3333-3333-333333333333', 'b3333333-3333-3333-3333-333333333333'), -- Ana -> Receptionist
                                                   ('c4444444-4444-4444-4444-444444444444', 'b2222222-2222-2222-2222-222222222222'), -- Pedro -> Mechanic
                                                   ('d5555555-5555-5555-5555-555555555555', 'b4444444-4444-4444-4444-444444444444'), -- João -> Customer
                                                   ('e6666666-6666-6666-6666-666666666666', 'b4444444-4444-4444-4444-444444444444'), -- Maria -> Customer
                                                   ('f7777777-7777-7777-7777-777777777777', 'b4444444-4444-4444-4444-444444444444'); -- Auto Center -> Customer

-- =====================================================
-- CUSTOMERS
-- =====================================================

INSERT INTO customer (id, user_id, name, cpf_cnpj, phone, created_at, updated_at) VALUES
                                                                                      ('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'd5555555-5555-5555-5555-555555555555', 'João Silva', '12345678901', '11987654321', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                                                                                      ('b1eebc99-9c0b-4ef8-bb6d-6bb9bd380a22', 'e6666666-6666-6666-6666-666666666666', 'Maria Santos', '23456789012', '11987654322', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                                                                                      ('c2eebc99-9c0b-4ef8-bb6d-6bb9bd380a33', 'f7777777-7777-7777-7777-777777777777', 'Auto Center Ltda', '12345678000190', '11987654323', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- =====================================================
-- VEHICLES
-- =====================================================

INSERT INTO vehicle (id, customer_id, plate, brand, model, "year", created_at, updated_at) VALUES
                                                                                               ('d3eebc99-9c0b-4ef8-bb6d-6bb9bd380a44', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'ABC1234', 'Toyota', 'Corolla', 2020, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                                                                                               ('e4eebc99-9c0b-4ef8-bb6d-6bb9bd380a55', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'XYZ5678', 'Honda', 'Civic', 2019, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                                                                                               ('f5eebc99-9c0b-4ef8-bb6d-6bb9bd380a66', 'b1eebc99-9c0b-4ef8-bb6d-6bb9bd380a22', 'DEF9012', 'Ford', 'Focus', 2021, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                                                                                               ('a6eebc99-9c0b-4ef8-bb6d-6bb9bd380a77', 'c2eebc99-9c0b-4ef8-bb6d-6bb9bd380a33', 'GHI3456', 'Chevrolet', 'Onix', 2022, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- =====================================================
-- SERVICES
-- =====================================================

INSERT INTO service (id, name, base_value) VALUES
                                               ('11111111-1111-1111-1111-111111111111', 'Oil Change', 150.00),
                                               ('22222222-2222-2222-2222-222222222222', 'Brake Pad Replacement', 350.00),
                                               ('33333333-3333-3333-3333-333333333333', 'Tire Rotation', 80.00),
                                               ('44444444-4444-4444-4444-444444444444', 'Engine Diagnostic', 200.00),
                                               ('55555555-5555-5555-5555-555555555555', 'Air Filter Replacement', 100.00),
                                               ('66666666-6666-6666-6666-666666666666', 'Battery Replacement', 450.00),
                                               ('77777777-7777-7777-7777-777777777777', 'Wheel Alignment', 120.00),
                                               ('88888888-8888-8888-8888-888888888888', 'Suspension Check', 180.00);

-- =====================================================
-- VEHICLE PARTS
-- =====================================================

INSERT INTO vehicle_part (id, name, stock_quantity, base_value) VALUES
                                                                    ('a1111111-1111-1111-1111-111111111111', 'Engine Oil 5W-30 (1L)', 50, 35.00),
                                                                    ('a2222222-2222-2222-2222-222222222222', 'Oil Filter', 30, 25.00),
                                                                    ('a3333333-3333-3333-3333-333333333333', 'Brake Pad Set', 20, 180.00),
                                                                    ('a4444444-4444-4444-4444-444444444444', 'Air Filter', 25, 45.00),
                                                                    ('a5555555-5555-5555-5555-555555555555', 'Spark Plug', 40, 30.00),
                                                                    ('a6666666-6666-6666-6666-666666666666', 'Car Battery 60Ah', 15, 380.00),
                                                                    ('a7777777-7777-7777-7777-777777777777', 'Wiper Blade Set', 35, 60.00),
                                                                    ('a8888888-8888-8888-8888-888888888888', 'Brake Disc', 12, 250.00);

-- =====================================================
-- ORDERS
-- =====================================================

-- Order 1: Oil change for João's Corolla (Completed)
INSERT INTO "order" (id, vehicle_id, details, status, total_value, payment_status, estimated_delivery_date, created_at, created_by, updated_at, last_modified_by) VALUES
    ('d1111111-1111-1111-1111-111111111111',
     'd3eebc99-9c0b-4ef8-bb6d-6bb9bd380a44',
     'Regular oil change service with filter replacement',
     'COMPLETED',
     210.00,
     'PAID',
     (CURRENT_TIMESTAMP - INTERVAL '2 days'),
     (CURRENT_TIMESTAMP - INTERVAL '3 days'),
     'c2222222-2222-2222-2222-222222222222',
     (CURRENT_TIMESTAMP - INTERVAL '2 days'),
     'c2222222-2222-2222-2222-222222222222');

-- Order 2: Brake service for Maria's Focus (In Progress)
INSERT INTO "order" (id, vehicle_id, details, status, total_value, payment_status, estimated_delivery_date, created_at, created_by, updated_at, last_modified_by) VALUES
    ('d2222222-2222-2222-2222-222222222222',
     'f5eebc99-9c0b-4ef8-bb6d-6bb9bd380a66',
     'Front brake pads and discs replacement',
     'IN_PROGRESS',
     880.00,
     'PARTIAL',
     (CURRENT_TIMESTAMP + INTERVAL '1 day'),
     (CURRENT_TIMESTAMP - INTERVAL '1 day'),
     'c3333333-3333-3333-3333-333333333333',
     CURRENT_TIMESTAMP,
     'c2222222-2222-2222-2222-222222222222');

-- Order 3: Complete maintenance for company vehicle (Pending)
INSERT INTO "order" (id, vehicle_id, details, status, total_value, payment_status, estimated_delivery_date, created_at, created_by, updated_at, last_modified_by) VALUES
    ('d3333333-3333-3333-3333-333333333333',
     'a6eebc99-9c0b-4ef8-bb6d-6bb9bd380a77',
     'Complete maintenance: oil, filters, alignment, and general inspection',
     'PENDING',
     750.00,
     'PENDING',
     (CURRENT_TIMESTAMP + INTERVAL '3 days'),
     CURRENT_TIMESTAMP,
     'c3333333-3333-3333-3333-333333333333',
     CURRENT_TIMESTAMP,
     'c3333333-3333-3333-3333-333333333333');

-- =====================================================
-- ORDER SERVICES
-- =====================================================

-- Order 1 services
INSERT INTO order_service (order_id, service_id, quantity, "value") VALUES
                                                                        ('d1111111-1111-1111-1111-111111111111', '11111111-1111-1111-1111-111111111111', 1, 150.00), -- Oil Change
                                                                        ('d1111111-1111-1111-1111-111111111111', '55555555-5555-5555-5555-555555555555', 1, 100.00); -- Air Filter

-- Order 2 services
INSERT INTO order_service (order_id, service_id, quantity, "value") VALUES
    ('d2222222-2222-2222-2222-222222222222', '22222222-2222-2222-2222-222222222222', 1, 350.00); -- Brake Pad Replacement

-- Order 3 services
INSERT INTO order_service (order_id, service_id, quantity, "value") VALUES
                                                                        ('d3333333-3333-3333-3333-333333333333', '11111111-1111-1111-1111-111111111111', 1, 150.00), -- Oil Change
                                                                        ('d3333333-3333-3333-3333-333333333333', '55555555-5555-5555-5555-555555555555', 1, 100.00), -- Air Filter
                                                                        ('d3333333-3333-3333-3333-333333333333', '77777777-7777-7777-7777-777777777777', 1, 120.00), -- Wheel Alignment
                                                                        ('d3333333-3333-3333-3333-333333333333', '44444444-4444-4444-4444-444444444444', 1, 200.00); -- Engine Diagnostic

-- =====================================================
-- ORDER VEHICLE PARTS
-- =====================================================

-- Order 1 parts
INSERT INTO order_vehicle_part (order_id, vehicle_part_id, quantity, "value") VALUES
                                                                                  ('d1111111-1111-1111-1111-111111111111', 'a1111111-1111-1111-1111-111111111111', 4, 35.00), -- Engine Oil x4
                                                                                  ('d1111111-1111-1111-1111-111111111111', 'a2222222-2222-2222-2222-222222222222', 1, 25.00), -- Oil Filter
                                                                                  ('d1111111-1111-1111-1111-111111111111', 'a4444444-4444-4444-4444-444444444444', 1, 45.00); -- Air Filter

-- Order 2 parts
INSERT INTO order_vehicle_part (order_id, vehicle_part_id, quantity, "value") VALUES
                                                                                  ('d2222222-2222-2222-2222-222222222222', 'a3333333-3333-3333-3333-333333333333', 1, 180.00), -- Brake Pad Set
                                                                                  ('d2222222-2222-2222-2222-222222222222', 'a8888888-8888-8888-8888-888888888888', 2, 250.00); -- Brake Disc x2

-- Order 3 parts
INSERT INTO order_vehicle_part (order_id, vehicle_part_id, quantity, "value") VALUES
                                                                                  ('d3333333-3333-3333-3333-333333333333', 'a1111111-1111-1111-1111-111111111111', 4, 35.00), -- Engine Oil x4
                                                                                  ('d3333333-3333-3333-3333-333333333333', 'a2222222-2222-2222-2222-222222222222', 1, 25.00), -- Oil Filter
                                                                                  ('d3333333-3333-3333-3333-333333333333', 'a4444444-4444-4444-4444-444444444444', 1, 45.00); -- Air Filter

-- =====================================================
-- ORDER PAYMENTS
-- =====================================================

-- Order 1 payment (full payment)
INSERT INTO order_payment (id, order_id, "value", payment_date, created_at, updated_at) VALUES
    ('e1111111-1111-1111-1111-111111111111',
     'd1111111-1111-1111-1111-111111111111',
     210.00,
     (CURRENT_TIMESTAMP - INTERVAL '2 days'),
     (CURRENT_TIMESTAMP - INTERVAL '2 days'),
     (CURRENT_TIMESTAMP - INTERVAL '2 days'));

-- Order 2 payment (partial payment)
INSERT INTO order_payment (id, order_id, "value", payment_date, created_at, updated_at) VALUES
    ('e2222222-2222-2222-2222-222222222222',
     'd2222222-2222-2222-2222-222222222222',
     400.00,
     (CURRENT_TIMESTAMP - INTERVAL '1 day'),
     (CURRENT_TIMESTAMP - INTERVAL '1 day'),
     (CURRENT_TIMESTAMP - INTERVAL '1 day'));

-- =====================================================
-- END OF SAMPLE DATA
-- =====================================================
