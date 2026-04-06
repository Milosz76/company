# Company Management API

A RESTful back-end for managing company departments, employees, managers, inventory items and accounts-payable invoices.  
Built with **Quarkus 3**, **Hibernate ORM**, **Jakarta EE 21**, **PostgreSQL 16** and packaged for **Docker**.

---

## Table of Contents

1. [Technology Stack](#technology-stack)
2. [Project Structure](#project-structure)
3. [Prerequisites](#prerequisites)
4. [Quick Start (Docker Compose)](#quick-start-docker-compose)
5. [Running Locally (Dev Mode)](#running-locally-dev-mode)
6. [Configuration](#configuration)
7. [API Overview](#api-overview)
8. [Swagger / OpenAPI](#swagger--openapi)
9. [Running Tests](#running-tests)
10. [Building a Native Image](#building-a-native-image)

---

## Technology Stack

| Technology | Version | Role |
|---|---|---|
| [Quarkus](https://quarkus.io) | 3.9.x | Application framework (supersonic Subatomic Java) |
| [Jakarta EE](https://jakarta.ee) | 10 | JAX-RS (REST), CDI, Bean Validation, JPA |
| [Hibernate ORM](https://hibernate.org/orm/) | 6.x | JPA provider / ORM |
| [PostgreSQL](https://www.postgresql.org) | 16 | Primary relational database |
| [H2](https://h2database.com) | embedded | In-memory database for unit/integration tests |
| [Lombok](https://projectlombok.org) | 1.18.x | Boilerplate reduction (getters, setters, constructors) |
| [SmallRye OpenAPI](https://github.com/smallrye/smallrye-open-api) | bundled | OpenAPI 3 + Swagger UI |
| [REST Assured](https://rest-assured.io) | bundled | HTTP-level integration testing |
| [JUnit 5](https://junit.org/junit5/) | bundled | Unit and integration test runner |
| [Docker](https://www.docker.com) | 24+ | Containerisation |
| [Docker Compose](https://docs.docker.com/compose/) | v2 | Local development orchestration |
| Java | 21 (LTS) | Target JVM |
| Maven | 3.9+ | Build tool |

---

## Project Structure

```
company/
├── src/
│   ├── main/
│   │   ├── docker/                    # Dockerfile variants (JVM, native, legacy-jar)
│   │   ├── java/org/company/
│   │   │   ├── assembler/             # DTO ↔ Entity mappers
│   │   │   │   ├── DepartmentAssembler.java
│   │   │   │   ├── EmployeeAssembler.java
│   │   │   │   └── ItemAssembler.java
│   │   │   ├── controller/            # JAX-RS REST endpoints
│   │   │   │   ├── DepartmentController.java
│   │   │   │   ├── EmployeeController.java
│   │   │   │   ├── ItemController.java
│   │   │   │   ├── ManagerController.java   ← added
│   │   │   │   └── PayableController.java   ← added
│   │   │   ├── dto/
│   │   │   │   ├── request/           # Inbound payloads
│   │   │   │   └── response/          # Outbound payloads
│   │   │   ├── model/                 # JPA entities + Status enum
│   │   │   └── service/               # Business logic + persistence
│   │   └── resources/
│   │       ├── application.properties
│   │       └── import.sql             # Dev/prod seed data
│   └── test/
│       ├── java/org/company/
│       │   ├── AssemblerTest.java          # Pure unit tests
│       │   ├── DepartmentControllerTest.java
│       │   ├── EmployeeControllerTest.java
│       │   ├── ItemControllerTest.java
│       │   ├── ManagerControllerTest.java
│       │   ├── PayableControllerTest.java
│       │   ├── GreetingResourceTest.java
│       │   └── GreetingResourceIT.java
│       └── resources/
│           └── import-test.sql        # Test seed data (H2)
├── docker-compose.yml
├── pom.xml
└── README.md
```

---

## Prerequisites

- Java 21+
- Maven 3.9+
- Docker + Docker Compose v2 (for containerised run)
- PostgreSQL 16 (only needed if running without Docker)

---

## Quick Start (Docker Compose)

```bash
# 1. Clone / unzip the project
cd company

# 2. Build the JVM jar (skip tests for a faster first build)
./mvnw package -DskipTests

# 3. Start PostgreSQL + application
docker-compose up -d

# 4. Tail logs
docker-compose logs -f app

# 5. Open Swagger UI
open http://localhost:8080/swagger-ui
```

To stop and clean up:

```bash
docker-compose down -v
```

---

## Running Locally (Dev Mode)

Quarkus Dev Mode gives you live-reload and an embedded Dev UI.

```bash
# Start a local PostgreSQL first (or adjust application.properties)
docker run -d \
  --name company_postgres \
  -e POSTGRES_DB=salescompany \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  postgres:16-alpine

# Start Quarkus in dev mode
./mvnw quarkus:dev
```

The application will be available at `http://localhost:8080`.  
Dev UI is at `http://localhost:8080/q/dev`.

---

## Configuration

All configuration lives in `src/main/resources/application.properties`.

| Property | Default | Description |
|---|---|---|
| `quarkus.datasource.jdbc.url` | `jdbc:postgresql://localhost:5432/salescompany` | JDBC connection URL |
| `quarkus.datasource.username` | `postgres` | Database username |
| `quarkus.datasource.password` | `postgres` | Database password |
| `quarkus.hibernate-orm.database.generation` | `drop-and-create` | Schema generation strategy |
| `quarkus.swagger-ui.always-include` | `true` | Expose Swagger UI in all profiles |

**Test profile** (`%test.*`) overrides the datasource to an in-memory H2 database so no external PostgreSQL is needed for tests.

Environment variables (Docker / Compose) override `application.properties` values using the standard Quarkus `QUARKUS_*` env-var naming convention.

---

## API Overview

All endpoints are under the `/api` prefix and produce/consume `application/json`.

### Departments — `/api/departments`

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/departments` | Create a department |
| `GET` | `/api/departments` | List all departments |
| `GET` | `/api/departments/{id}` | Get department by id |
| `PUT` | `/api/departments/{id}` | Update a department |
| `DELETE` | `/api/departments/{id}` | Delete a department |

### Managers — `/api/managers`

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/managers/department/{departmentName}` | Create a manager |
| `GET` | `/api/managers` | List all managers |
| `GET` | `/api/managers/{id}` | Get manager by id |
| `PUT` | `/api/managers/{id}/department/{departmentName}` | Update a manager |
| `DELETE` | `/api/managers/{id}` | Delete a manager |

### Employees — `/api/employees`

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/employees/department/{departmentId}/manager/{managerId}` | Create an employee |
| `GET` | `/api/employees` | List all employees |
| `GET` | `/api/employees/{id}` | Get employee by id |
| `GET` | `/api/employees/jobtitle/{jobTitle}` | Filter by job title |
| `GET` | `/api/employees/department/{name}` | Filter by department |
| `GET` | `/api/employees/manager/{firstName}/{lastName}` | Filter by manager name |
| `PUT` | `/api/employees/{employeeId}/department/{departmentId}/manager/{managerId}` | Update employee |
| `DELETE` | `/api/employees/{id}` | Delete employee |

### Items — `/api/items`

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/items/department/{departmentId}` | Create an item |
| `GET` | `/api/items` | List all items |
| `GET` | `/api/items/{id}` | Get item by id |
| `GET` | `/api/items/name/{name}` | Filter by name |
| `GET` | `/api/items/category/{category}` | Filter by category |
| `GET` | `/api/items/supplier/{supplier}` | Filter by supplier |
| `PUT` | `/api/items/{id}/department/{departmentName}` | Update item |
| `DELETE` | `/api/items/{id}` | Delete item |

### Payables — `/api/payables`

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/payables/department/{departmentName}` | Create a payable invoice |
| `GET` | `/api/payables` | List all payables |
| `GET` | `/api/payables/{id}` | Get payable by id |
| `GET` | `/api/payables/status/{status}` | Filter by status (`PENDING`, `PAID`, `OVERDUE`, `CANCELLED`) |
| `GET` | `/api/payables/department/{departmentName}` | Filter by department |
| `PUT` | `/api/payables/{id}/department/{departmentName}` | Update payable |
| `DELETE` | `/api/payables/{id}` | Delete payable |

---

## Swagger / OpenAPI

Once the application is running, interactive API documentation is available at:

- **Swagger UI**: `http://localhost:8080/swagger-ui`
- **OpenAPI spec (JSON/YAML)**: `http://localhost:8080/openapi`

---

## Running Tests

Tests use an in-memory H2 database — no external services needed.

```bash
# Run all unit and integration tests
./mvnw test

# Run a specific test class
./mvnw test -Dtest=DepartmentControllerTest

# Run only unit tests (no Quarkus context)
./mvnw test -Dtest=AssemblerTest
```

### Test coverage

| Test Class | Type | Coverage |
|---|---|---|
| `AssemblerTest` | Unit | All assembler mapping paths including null/edge cases |
| `DepartmentControllerTest` | Integration | Full CRUD + validation + 404 scenarios |
| `EmployeeControllerTest` | Integration | Full CRUD + all filter endpoints |
| `ItemControllerTest` | Integration | Full CRUD + category/name/supplier filters |
| `ManagerControllerTest` | Integration | Full CRUD + 404 scenarios |
| `PayableControllerTest` | Integration | Full CRUD + status filter + bad-status 400 |
| `GreetingResourceTest` | Integration | Smoke test |

---

## Building a Native Image

Requires GraalVM 21+ with the `native-image` tool installed (or use Docker with Mandrel/GraalVM image).

```bash
# Native build with local GraalVM
./mvnw package -Pnative

# Native build inside Docker (no local GraalVM required)
./mvnw package -Pnative -Dquarkus.native.container-build=true

# Run the native binary
./target/acme-1.0.0-SNAPSHOT-runner
```

## Security (JAAS + CDI)

### Overview

The API is secured using **Quarkus Security JPA** – a JAAS-compatible identity store backed by the `app_user` database table. Authentication uses **HTTP Basic Auth**; all credentials are verified against BCrypt-hashed passwords.

### Roles

| Role | Description |
|---|---|
| `ADMIN` | Full read/write access to every resource including user management |
| `MANAGER` | Read/write access to employees and items; read-only for departments and payables |
| `VIEWER` | Read-only access to all resources |

### Access-control matrix

| Endpoint group | ADMIN | MANAGER | VIEWER |
|---|---|---|---|
| `GET /api/departments/**` | ✅ | ✅ | ✅ |
| `POST/PUT/DELETE /api/departments/**` | ✅ | ❌ | ❌ |
| `GET /api/employees/**` | ✅ | ✅ | ✅ |
| `POST/PUT/DELETE /api/employees/**` | ✅ | ✅ | ❌ |
| `GET /api/items/**` | ✅ | ✅ | ✅ |
| `POST/PUT/DELETE /api/items/**` | ✅ | ✅ | ❌ |
| `GET /api/managers/**` | ✅ | ✅ | ✅ |
| `POST/PUT/DELETE /api/managers/**` | ✅ | ❌ | ❌ |
| `GET /api/payables/**` | ✅ | ✅ | ✅ |
| `POST/PUT/DELETE /api/payables/**` | ✅ | ❌ | ❌ |
| `POST /api/auth/register` | ✅ | ✅ | ✅ (all) |
| `POST /api/auth/register/admin` | ✅ | ❌ | ❌ |
| `GET /api/auth/users` | ✅ | ❌ | ❌ |
| `/swagger-ui`, `/openapi`, `/hello` | public | public | public |

### Default seed accounts

Three accounts are inserted by `import.sql` (password: `password` for all):

| Username | Role | Password |
|---|---|---|
| `admin` | `ADMIN` | `password` |
| `manager` | `MANAGER` | `password` |
| `viewer` | `VIEWER` | `password` |

> **Change these immediately in production.**

### CDI components

| Class | Type | Purpose |
|---|---|---|
| `@Logged` | Interceptor binding | Marks beans/methods for audit logging |
| `AuditInterceptor` | CDI Interceptor | Logs user, method, duration and outcome for every `@Logged` call |
| `@CurrentUser` | CDI Qualifier | Qualifies username `Optional<String>` and `Set<String>` roles at injection points |
| `CurrentUserProducer` | CDI Producer | Produces `Principal`, `Optional<String>` username and `Set<String>` roles from `SecurityIdentity` |
| `EntityManagerProducer` | CDI Producer | Exposes `EntityManager` as an injectable CDI bean |

### Audit log format

Every service-layer method call emits a structured log line:

```
AUDIT | user=admin                | method=DepartmentService#createNewDepartment | duration=12ms  | status=OK
AUDIT | user=viewer               | method=ItemService#getAllItems               | duration=3ms   | status=OK
AUDIT | user=anonymous            | method=AuthService#register                 | duration=45ms  | status=OK
AUDIT | user=admin                | method=EmployeeService#removeEmployee        | duration=2ms   | status=EXCEPTION: Employee with id 99 not found
```

### Registering users via the API

```bash
# Self-register as VIEWER (no auth required)
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","password":"mySecurePass"}'

# Register with a specific role (ADMIN credentials required)
curl -X POST http://localhost:8080/api/auth/register/admin \
  -u admin:password \
  -H "Content-Type: application/json" \
  -d '{"username":"bob","password":"myPass","role":"MANAGER"}'

# Call a protected endpoint
curl -u alice:mySecurePass http://localhost:8080/api/departments
```
