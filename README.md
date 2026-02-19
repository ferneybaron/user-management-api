# User Management API

User Management API is a production-ready, extensible RESTful service built with **Spring Boot**. It provides endpoints for creating, reading, updating, and deleting user records, following a clean hexagonal (ports and adapters) architecture for maintainability, testability, and flexibility.

---

## Table of Contents

- [Overview](#overview)
- [Project Structure](#project-structure)
- [Design Patterns and Principles](#design-patterns-and-principles)
- [How It Works](#how-it-works)
- [Getting Started](#getting-started)
- [Configuration](#configuration)
- [Testing](#testing)
- [Docker Support](#docker-support)
- [Extending the App](#extending-the-app)
- [Troubleshooting](#troubleshooting)
- [License](#license)

---

## Overview

This project demonstrates a robust approach to user management using:

- **Spring Boot** for rapid development and dependency injection
- **Hexagonal architecture** for clear separation of concerns
- **CQRS** (Command Query Responsibility Segregation) for optimized data access
- **Domain-Driven Design** for rich business logic
- **Centralized exception handling** for consistent error responses

---

## Project Structure

```
user-management-api/

### API Documentation

- Interactive Swagger UI: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- OpenAPI JSON docs: [http://localhost:8080/api-docs](http://localhost:8080/api-docs)

Use Swagger UI to explore, test, and view detailed documentation for all endpoints.
├── Dockerfile                   # Docker image definition
├── gradlew, gradlew.bat         # Gradle wrapper scripts
├── settings.gradle              # Gradle settings
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/fbaron/user/
│   │   │       ├── Application.java         # Spring Boot entry point
│   │   │       ├── core/                    # Business logic, domain, use cases, repository interfaces, exceptions
│   │   │       │   ├── model/               # Domain models/entities (User, UserRole, etc.)
│   │   │       │   ├── repository/          # Repository interfaces (ports)
│   │   │       │   ├── service/             # Application services (business logic)
│   │   │       │   ├── usecase/             # Use case interfaces
│   │   │       │   └── exception/           # Domain exceptions
│   │   │       ├── web/                     # Driving adapters (REST API layer)
│   │   │       │   ├── rest/                # REST controllers/adapters
│   │   │       │   ├── dto/                 # Data Transfer Objects (DTOs)
│   │   │       │   └── mapper/              # DTO mappers
│   │   │       ├── data/                    # Driven adapters (persistence layer)
│   │   │       │   └── jpa/                 # JPA adapters
│   │   │       │       ├── UserJpaAdapter.java         # JPA adapter implementation
│   │   │       │       ├── entity/
│   │   │       │       │   └── UserJpaEntity.java      # JPA entity
│   │   │       │       ├── mapper/
│   │   │       │       │   └── UserJpaMapper.java      # JPA mapper
│   │   │       │       └── repository/
│   │   │       │           └── UserJpaRepository.java  # JPA repository
│   │   │       ├── config/                  # Configuration, bean setup, exception handling
│   │   │       │   ├── UserBeanConfiguration.java      # Spring bean configuration
│   │   │       │   ├── exception/
│   │   │       │   │   └── GlobalExceptionHandler.java # Global exception handler
│   │   │       │   └── openapi/
│   │   │       │       └── OpenApiConfig.java          # OpenAPI/Swagger config
│   │   └── resources/
│   │       ├── application.yaml             # Main configuration
│   │       ├── application-local.yaml       # Local/dev configuration
│   │       └── db/
│   │           └── migration/
│   │               └── V1__create_users_table.sql  # Database migration script
│   └── test/
│       └── java/com/fbaron/user/            # Unit and integration tests
└── ...
```

---

## Design Patterns and Principles

This project applies several modern patterns and principles:

### Hexagonal Architecture (Ports and Adapters)

- **core**: Pure business logic, framework-agnostic, contains domain models, services, use cases, and repository interfaces.
- **web**: Driving adapter, exposes REST endpoints, translates HTTP requests to use case calls, and maps responses.
- **data**: Driven adapter, implements persistence ports using JPA and database entities.
- **config**: Application configuration, bean setup, and exception handling.

**Benefits:**

- Testable business logic (core) with simple mocks
- Framework independence for the core
- Replaceable adapters (e.g., swap database or API layer)
- Explicit module boundaries

### Repository Pattern with CQRS

Read and write operations are separated via distinct repository interfaces:

- `UserQueryRepository`: Read operations (find by ID, list, etc.)
- `UserCommandRepository`: Write operations (save, update, delete)

### Use Case Pattern

Application capabilities are defined as explicit interfaces (e.g., `RegisterUserUseCase`, `GetUserUseCase`). Services implement these interfaces, and REST controllers depend on them, not on concrete implementations. This improves testability and clarity.

### Dependency Inversion Principle

High-level business logic depends on abstractions (interfaces), and low-level infrastructure implements those abstractions. The core module has no Spring or database dependencies.

### Mapper Pattern and Boundary Translation

Mappers (e.g., `UserDtoMapper`, `UserJpaMapper`) translate between:

- DTOs (web layer, HTTP contract)
- Domain models (core, business logic)
- JPA entities (data, persistence)

### Domain-Driven Design (DDD) Elements

Domain models represent business concepts (e.g., `User`, `UserRole`). Domain exceptions (e.g., `UserAlreadyExistsException`) express business rule violations. Value objects and enums encapsulate business rules.

### Builder Pattern

Domain models use Lombok's `@Builder` for clean, immutable object construction.

### Centralized Exception Handling

Spring's `@RestControllerAdvice` and a `GlobalExceptionHandler` translate domain exceptions into consistent HTTP error responses (RFC 7807 Problem Details format).

### Pattern Synergy

These patterns work together to create a system that is:

- **Testable**: Business logic isolated from infrastructure
- **Maintainable**: Clear separation of concerns
- **Flexible**: Infrastructure can be changed without affecting business rules
- **Understandable**: Code structure mirrors business concepts

---

## How It Works

1. **Startup**: The application starts from `Application.java`, initializing the Spring context and embedded server.
2. **Routing**: HTTP requests are mapped to REST adapters in `web/rest`, which delegate to use case interfaces in `core/usecase`.
3. **Business Logic**: Use cases are implemented by services in `core/service`, which operate on domain models and enforce business rules.
4. **Persistence**: Services interact with repository interfaces in `core/repository`, which are implemented by JPA adapters in `data/jpa`.
5. **Response**: Data is mapped to DTOs and returned as JSON, following RESTful conventions.
6. **Error Handling**: Domain exceptions are translated to HTTP error responses by the global exception handler.

---

## Getting Started

### Prerequisites

- Java 21 (required, as specified in build.gradle)
- Gradle (use the wrapper, no need to install globally)
- (Optional) Docker, if running in a container

### Steps

1. **Clone the repository**

```sh
git clone https://gitlab.com/ferney.estupinan/user-management-api.git
cd user-management-api
```

2. **Build the project**

```sh
./gradlew build
```

3. **Run the application**

```sh
./gradlew bootRun
```

The app will start on [http://localhost:8080](http://localhost:8080) by default.

4. **API Usage**

The main endpoints for user management are:

| Method | Path               | Description         |
| ------ | ------------------ | ------------------- |
| POST   | /api/v1/users      | Register a new user |
| GET    | /api/v1/users      | Get all users       |
| GET    | /api/v1/users/{id} | Get user by ID      |
| PUT    | /api/v1/users/{id} | Edit user by ID     |
| DELETE | /api/v1/users/{id} | Delete user by ID   |

All endpoints accept/return JSON.

### Example Requests & Responses

#### Register a User

```sh
curl -X POST http://localhost:8080/api/v1/users \
	-H 'Content-Type: application/json' \
	-d '{
		"username": "jdoe",
		"email": "jdoe@example.com",
		"firstName": "John",
		"lastName": "Doe",
		"role": "USER"
	}'
```

**Response:**

```json
{
  "id": "0f4df2de-fffb-4a24-9891-381ecf4f0f87",
  "username": "jdoe",
  "email": "jdoe@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "role": "USER",
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00",
  "active": true
}
```

#### Get All Users

```sh
curl http://localhost:8080/api/v1/users
```

**Response:**

```json
[
  {
    "id": "0f4df2de-fffb-4a24-9891-381ecf4f0f87",
    "username": "jdoe",
    "email": "jdoe@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "role": "USER",
    "createdAt": "2024-01-15T10:30:00",
    "updatedAt": "2024-01-15T10:30:00",
    "active": true
  }
]
```

#### Get User by ID

```sh
curl http://localhost:8080/api/v1/users/0f4df2de-fffb-4a24-9891-381ecf4f0f87
```

**Response:**

```json
{
  "id": "0f4df2de-fffb-4a24-9891-381ecf4f0f87",
  "username": "jdoe",
  "email": "jdoe@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "role": "USER",
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00",
  "active": true
}
```

#### Edit User

```sh
curl -X PUT http://localhost:8080/api/v1/users/0f4df2de-fffb-4a24-9891-381ecf4f0f87 \
	-H 'Content-Type: application/json' \
	-d '{
		"email": "jdoe@jdoe.com",
		"firstName": "Jane",
		"lastName": "Doe II",
		"role": "ADMIN",
		"active": true
	}'
```

**Response:**

```json
{
  "id": "0f4df2de-fffb-4a24-9891-381ecf4f0f87",
  "username": "jdoe",
  "email": "jdoe@jdoe.com",
  "firstName": "Jane",
  "lastName": "Doe II",
  "role": "ADMIN",
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:35:00",
  "active": true
}
```

#### Delete User

```sh
curl -X DELETE http://localhost:8080/api/v1/users/0f4df2de-fffb-4a24-9891-381ecf4f0f87
```

**Response:**
HTTP 204 No Content

## CI/CD Pipeline

This project uses Google Cloud Build for CI/CD automation. The pipeline (see `cloudbuild.yaml`) performs:

- Automated tests with Gradle
- Build of the Spring Boot JAR
- Docker image build and push to Google Artifact Registry
- Deployment to Google Cloud Run

Secrets for database credentials are managed via Google Secret Manager and injected at deploy time.

You can adapt the pipeline for GitLab CI or other providers as needed.

---

## Configuration

- Edit `src/main/resources/application.yaml` to change database, port, or other settings.
- Use `application-local.yaml` for local development overrides.
- Environment variables can override configuration for production deployments.
- Database migrations are managed in `src/main/resources/db/migration/`.

### Environment Variables

The following environment variables can be set to override configuration (defaults shown):

| Variable                   | Default Value                            | Description           |
| -------------------------- | ---------------------------------------- | --------------------- |
| ENVIRONMENT                | local                                    | Active Spring profile |
| SPRING_DATASOURCE_URL      | jdbc:postgresql://localhost:5432/user_db | Database JDBC URL     |
| SPRING_DATASOURCE_USERNAME | postgres                                 | Database username     |
| SPRING_DATASOURCE_PASSWORD | password                                 | Database password     |

Other relevant settings:

- JPA dialect: `org.hibernate.dialect.PostgreSQLDialect`
- Flyway migration location: `classpath:db/migration`
- Actuator health endpoint: `/actuator/health`
- OpenAPI docs: `/api-docs`
- Swagger UI: `/swagger-ui/index.html`

---

## Testing

Run all tests with:

```sh
./gradlew test
```

Unit and integration tests are located under `src/test/java/com/fbaron/user/`.

### Test Coverage

Jacoco is used for test coverage reporting. After running tests, view the coverage report at:

- `build/reports/jacoco/test/html/index.html`

Open this file in your browser to see detailed coverage metrics, including the coverage percentage for classes, methods, and lines.

**Recommended:** Maintain coverage above 80% for reliability. The actual coverage percentage is shown at the top of the Jacoco report.

---

## Docker Support

To build and run the app in Docker:

```sh
docker build -t user-management-api .
docker run -p 8080:8080 \
	-e SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/user_db \
	-e SPRING_DATASOURCE_USERNAME=postgres \
	-e SPRING_DATASOURCE_PASSWORD=password \
	-e ENVIRONMENT=local \
	user-management-api
```

---

### Docker Compose (Recommended for Local Development)

For local development, you can use Docker Compose to run both the API and a PostgreSQL database:

Example `docker-compose.yml`:

```yaml
version: '3.8'
services:
    db:
        image: postgres:16
        environment:
            POSTGRES_DB: user_db
            POSTGRES_USER: postgres
            POSTGRES_PASSWORD: password
        ports:
            - "5432:5432"
        healthcheck:
            test: ["CMD-SHELL", "pg_isready -U postgres"]
            interval: 10s
            timeout: 5s
            retries: 5
    api:
        build: .
        environment:
            SPRING_DATASOURCE_URL: jdbc:postgresql://db:5432/user_db
            SPRING_DATASOURCE_USERNAME: postgres
            SPRING_DATASOURCE_PASSWORD: password
            ENVIRONMENT: local
        ports:
            - "8080:8080"
        depends_on:
            db:
                condition: service_healthy
```

Start with:

```sh
docker compose up --build
```

This will launch both the database and the API, pre-configured for local development.

---

## Extending the App

- Add new features by creating new controllers (web/rest), services (core/service), and repositories (core/repository, data/jpa/repository).
- Integrate with databases by configuring JPA/Hibernate in `application.yaml` and adding new JPA entities/adapters.
- Secure endpoints using Spring Security.
- Add monitoring, logging, or tracing as needed.

---

## Troubleshooting

- Check logs in the console for errors.
- Ensure ports are not in use.
- Verify Java version compatibility.
- For Docker issues, ensure images are rebuilt after code changes.

---

## 👨‍💻 Developer Information

- **Name:** Ferney Estupiñán Barón
- **Role:** Senior Full Stack Engineer
- **Email:** [ferney.estupinanb@gmail.com]
- **GitHub:** [github.com/ferneybaron](https://github.com/ferneybaron)
- **GitLab:** [gitlab.com/ferney.estupinan](https://gitlab.com/ferney.estupinan)
- **LinkedIn:** [linkedin.com/in/ferney-estupinan-baron](https://www.linkedin.com/in/ferney-estupinan-baron)

---

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
