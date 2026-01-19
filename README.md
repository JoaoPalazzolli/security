# fiap-mechanicshop

MVP back-end system for an auto repair shop, built using Domain-Driven Design and a layered monolithic architecture. It manages service orders, customers, vehicles, and parts inventory, exposing secure RESTful APIs with JWT-based authentication and a focus on software quality and maintainability.

## 🚀 Quick Start

### Prerequisites

- Java 21
- Docker (for PostgreSQL)
- Gradle (via wrapper)

### Local Database Setup (PostgreSQL)

This project uses **PostgreSQL** running in Docker for the local environment. Database credentials are provided via `DB_*` environment variables, which are used both by the Docker container and the Spring Boot application.

**1. Start PostgreSQL with Docker (local):**

On macOS/Linux (zsh/bash):

```bash
DB_HOST=localhost \
DB_PORT=5433 \
DB_NAME=mechanicshop_local \
DB_USER=postgres \
DB_PASSWORD=postgres \
docker compose up -d
```

Check if the container is running:

```bash
docker compose ps
```

### Run the Application (local profile)

You can run the application in two ways:

**Option A – using the Gradle task `runLocal` (recommended):**

```bash
./gradlew runLocal
```

The `runLocal` task configures the following environment variables internally.

The application will be available at: `http://localhost:8080`

### API Documentation

Swagger UI: `http://localhost:8080/swagger-ui.html`

## 🗄️ Database

More information [here](docs/database).

## 📁 Project Structure

```text
src/
├── main/
│   ├── java/com/fiap/mechanicshop/
│   │   ├── config/          # Spring configuration
│   │   ├── controller/      # REST controllers
│   │   ├── domain/
│   │   │   └── model/       # Domain entities
│   │   ├── dto/             # Data Transfer Objects
│   │   ├── exception/       # Exception handling
│   │   ├── repository/      # JPA repositories
│   │   ├── security/        # Security configuration
│   │   └── service/         # Business logic
│   └── resources/
│       ├── application-*.yml # Environment-specific configuration
│       └── db/migration/     # Flyway migration scripts
└── test/                     # Unit and integration tests
```

## 🛠 Tech Stack

- Java 21
- Spring Boot 3.5.8
- Spring Security + JWT
- PostgreSQL 15
- Flyway (database migrations)
- Lombok
- Swagger/OpenAPI
- JUnit 5 + Jacoco

