# Database — Mechanic Shop

Consolidated documentation of the Mechanic Shop system database model.

---

## 📐 ER Diagram

![Database Diagram](database_diagram.png)

**Interactive Diagram**: [`database_diagram_mermaid.mmd`](database_diagram_mermaid.mmd) (visualize at https://mermaid.live/)

---

## 🏗️ Domain Structure

### 1. Customer Domain
- **Customer** — Customers (individual/business) with unique tax ID
- **Vehicle** — Vehicles with unique license plate

### 2. Order Aggregate (DDD)
- **Order** — Service order (aggregate root)
- **OrderService** — Applied services
- **OrderVehiclePart** — Used parts
- **OrderPayment** — Payments

### 3. Catalog Domain
- **Service** — Service catalog
- **VehiclePart** — Parts catalog (stock control)

### 4. Security Domain
- **User** — System users
- **Profile** — Profiles/Roles
- **AccessProfile** — Granular permissions (1:1 with Profile)
- **RefreshToken** — JWT tokens

---

## 📊 Main Relationships

```
CUSTOMER (1) ──► (N) VEHICLE (1) ──► (N) ORDER
                                        │
                     ┌──────────────────┼──────────────────┐
                     │                  │                  │
              ORDER_SERVICE      ORDER_VEHICLE_PART   ORDER_PAYMENT
                     │                  │
                     ▼                  ▼
                 SERVICE          VEHICLE_PART

USER (N) ◄──► (M) PROFILE (1) ──► (1) ACCESS_PROFILE
  │
  └──► (N) REFRESH_TOKEN
```

## 🗂️ Tables (Summary)

| Table | PK | Main Fields | Notes |
|-------|-------|-------------|-------|
| **customer** | UUID | cpf_cnpj (UK), phone (UK), name | Individual/business customer |
| **vehicle** | UUID | plate (UK), customer_id (FK), brand, model, year | Customer vehicle |
| **service** | UUID | name, base_value | Service catalog |
| **vehicle_part** | UUID | name, stock_quantity (≥0), base_value | Parts catalog |
| **"user"** | UUID | document_number (UK), password_hash, active | Reserved word escaped |
| **profile** | UUID | name | Profiles/Roles |
| **access_profile** | UUID (FK) | 7 boolean fields (menu, vehicle, user...) | Shared PK with profile |
| **user_profile** | Composite PK | user_id (FK), profile_id (FK) | N:M join table |
| **refresh_token** | UUID | user_id (FK), token (UK), expires_at, revoked | JWT tokens |
| **"order"** | UUID | vehicle_id (FK), status (ENUM), payment_status (ENUM), total_value, created_by (FK), last_modified_by (FK) | Aggregate root |
| **order_service** | Composite PK | order_id (FK), service_id (FK), quantity, value | Join entity |
| **order_vehicle_part** | Composite PK | order_id (FK), vehicle_part_id (FK), quantity, value | Join entity |
| **order_payment** | UUID | order_id (FK), value, payment_date | Payments |

---

## 📦 Migrations (Flyway)

### V1__initial_schema.sql
**Location**: `src/main/resources/db/migration/`

- Creates 12 tables with PKs, FKs, Unique/Check constraints
- 25+ indexes (FKs + search + composite)
- ~300 SQL lines
- PostgreSQL compatible (reserved words escaped)

### V2__sample_data.sql
**Location**: `src/main/resources/db/migration/`

---

## 🚀 Quick Start Guide

### 1. Database Setup (Docker)
```bash
docker-compose up -d
```

### 2. Build & Run
```bash
./gradlew clean build
./gradlew bootRun --args='--spring.profiles.active=local'
```

### 3. Verification
```bash
psql -h localhost -U mechanicshop_user -d mechanicshop
\dt                    # List tables
SELECT * FROM customer;
```

---

## 📚 References

### Diagrams and Visual Documentation
- [`database/database_diagram.png`](database_diagram.png) — ER Diagram (image)
- [`database/database_diagram_mermaid.mmd`](database_diagram_mermaid.mmd) — Interactive Mermaid diagram
- [`ENTITY_RELATIONSHIP_MAP.md`](./ENTITY_RELATIONSHIP_MAP.md) — Visual ASCII diagram with cardinalities

### Migration Scripts
- [`src/main/resources/db/migration/V1__initial_schema.sql`](../../src/main/resources/db/migration/V1__initial_schema.sql) — SQL Schema
- [`src/main/resources/db/migration/V2__sample_data.sql`](../../src/main/resources/db/migration/V2__sample_data.sql) — Test data

### External Links
- [PostgreSQL Docs](https://www.postgresql.org/docs/)
- [Spring Data JPA](https://docs.spring.io/spring-data/jpa/docs/current/reference/html/)
- [Flyway Docs](https://flywaydb.org/documentation/)
