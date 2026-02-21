# Visitly Backend

A User Management System with Role-Based Access Control (RBAC) built with Spring Boot 3, MySQL, and RabbitMQ.

**Assignment submission:** This project can be started with **`docker-compose up`** (recommended) or **`./mvnw spring-boot:run`**. See [Quick Start](#quick-start) below.

- **[Product overview](PRODUCT.md)** – What the system does (for reviewers/interviewers).
- **[Test cases](TEST_CASES.md)** – List of unit and integration test cases.
- **[Postman](postman/)** – API collection and setup (`postman/Visitly-API.postman_collection.json`).
- **[Docker guide](DOCKER_GUIDE.md)** – Step-by-step: prerequisites, run with Docker, verify APIs.

## Tech Stack

- **Java 17** + **Spring Boot 3.2.x**
- **Spring Security** + **JWT** (stateless authentication)
- **MySQL 8** + **Spring Data JPA**
- **RabbitMQ** (event publishing)
- **MapStruct** (DTO mapping) + **Lombok**
- **SpringDoc / Swagger UI** (API documentation)
- **Docker** + **Docker Compose**

---

## Quick Start

### Option 1: Run with Docker (Recommended)

**Prerequisites:** Docker + Docker Compose installed

```bash
# Clone the repo
git clone <your-repo-url>
cd VisitlyBackendProject

# Start everything (MySQL + RabbitMQ + App)
docker-compose up --build
```

- **API:** http://localhost:8080
- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **RabbitMQ Management UI:** http://localhost:15672 (username: `guest`, password: `guest`)

---

### Option 2: Run Locally

**Prerequisites:** Java 17, Maven, MySQL 8 running locally

**1. Create the database:**
```sql
CREATE DATABASE visitlydb;
CREATE USER 'visitly'@'localhost' IDENTIFIED BY 'visitly_pass';
GRANT ALL PRIVILEGES ON visitlydb.* TO 'visitly'@'localhost';
```

**2. Update `src/main/resources/application.yml`** if your DB credentials differ.

**3. Start the app:**
```bash
./mvnw spring-boot:run
```
(Requires Java 17 and MySQL — and optionally RabbitMQ — running locally.)

> **Note:** RabbitMQ events are published during registration and login. If RabbitMQ is not running locally, the API still works — event failures are caught and logged as ERROR without affecting the response.

---

## Database Schema and Migrations

- **Schema:** Tables are created by Hibernate on startup (`ddl-auto: update`). No manual DDL is required.
- **Tables:** `users`, `roles`, `user_roles` (join table). See entity classes in `src/main/java/com/visitly/backend/entity/`.
- **Seed data:** `src/main/resources/data.sql` runs after the schema is created (via `defer-datasource-initialization`). It inserts default roles (`USER`, `ADMIN`) and one admin user (`admin@visitly.io` / `Admin@123`).
- **Production:** For production, replace `ddl-auto: update` with versioned migrations (e.g. Flyway or Liquibase).

---

## Default Users (Seeded on Startup)

| Email | Password | Role |
|-------|----------|------|
| `admin@visitly.io` | `Admin@123` | ADMIN |

> Regular users are created via `POST /api/users/register` and are assigned the `USER` role automatically.

---

## API Endpoints

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| `POST` | `/api/users/register` | None | Register a new user |
| `POST` | `/api/users/login` | None | Login, returns JWT |
| `GET` | `/api/users/me` | JWT | Get current user profile |
| `POST` | `/api/roles` | JWT (ADMIN) | Create a new role |
| `POST` | `/api/users/{userId}/roles` | JWT (ADMIN) | Assign roles to a user |
| `GET` | `/api/admin/stats` | JWT (ADMIN) | Total users + last login times |

Full API documentation with request/response examples is available via **Swagger UI** at `/swagger-ui.html`.

### Example: Register
```bash
curl -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d '{"username": "john", "email": "john@example.com", "password": "secret123"}'
```

### Example: Login
```bash
curl -X POST http://localhost:8080/api/users/login \
  -H "Content-Type: application/json" \
  -d '{"email": "john@example.com", "password": "secret123"}'
```

### Example: Authenticated request
```bash
curl http://localhost:8080/api/users/me \
  -H "Authorization: Bearer <your-jwt-token>"
```

---

## Running Tests

```bash
# Run all tests (uses H2 in-memory DB — no MySQL or RabbitMQ needed)
./mvnw test
```

Tests are split into:
- **Unit tests** (`src/test/java/.../unit/`) — `UserServiceTest`, `AuthServiceTest`, `JwtUtilTest`, `RoleServiceTest`
- **Integration tests** (`src/test/java/.../integration/`) — `AuthControllerIT`, `AdminControllerIT`

See [TEST_CASES.md](TEST_CASES.md) for the full test case list. For manual API testing, use the [Postman collection](postman/Visitly-API.postman_collection.json).

---

## Design Decisions and Assumptions

### JWT Authentication
- Stateless — no server-side sessions
- Token contains: `sub` (userId), `email`, `roles`, `iat`, `exp`
- Expiry: 24 hours (no refresh token — not required by the assignment)
- Invalid/expired tokens: filter passes through; Spring Security returns 401

### Password Security
- BCrypt with strength 10
- Never returned in any response DTO

### Event Publishing (RabbitMQ)
- Events published after registration and login: `user.registered` and `user.loggedin` queues
- Failure to publish is logged as ERROR but does **not** affect the API response (fire-and-forget)

### Schema Management
- Hibernate `ddl-auto=update` for development speed
- For production, Flyway or Liquibase would be the right choice for versioned migrations

### Role Assignment
- Every new user gets the `USER` role by default on registration
- ADMIN can assign additional roles via `POST /api/users/{userId}/roles`
- Spring Security uses the `ROLE_` prefix convention (e.g., `ROLE_ADMIN` for `hasRole('ADMIN')`)

### Caching
- `/api/users/me` response is cached per email using Caffeine (TTL: 5 minutes)
- No Redis dependency needed for this scope

---

## Project Structure

```
src/main/java/com/visitly/backend/
├── config/          # SecurityConfig, RabbitMQConfig, OpenApiConfig
├── controller/      # UserController, RoleController, AdminController
├── dto/             # request/ and response/ DTOs
├── entity/          # User, Role
├── exception/       # GlobalExceptionHandler + custom exceptions
├── mapper/          # MapStruct UserMapper
├── repository/      # UserRepository, RoleRepository
├── security/        # JwtUtil, JwtAuthFilter, UserDetailsServiceImpl
└── service/         # UserService, AuthService, RoleService, AdminService, EventPublisherService
```
