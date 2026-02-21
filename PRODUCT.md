# Visitly User Management – Product Overview

Short product description for reviewers and interviewers.

---

## What It Does

This service is a **User Management API with Role-Based Access Control (RBAC)**. It allows:

- **Registration and login** – Users sign up with username, email, and password; they log in and receive a JWT.
- **Profile** – Authenticated users can view their own profile (id, username, email, roles).
- **Role management (admin only)** – Admins can create new roles and assign roles to users.
- **Admin stats** – Admins can view basic stats (total users, last login times).

It is built for a backend screening assignment: secure, layered, and runnable locally or via Docker.

---

## Target Users

- **End users**: Register, login, and view their profile.
- **Admins**: Manage roles and view stats.

---

## Main Features

| Feature | Description |
|--------|-------------|
| Registration | POST /api/users/register – email must be unique; password stored hashed (BCrypt). |
| Login | POST /api/users/login – returns JWT; used in `Authorization: Bearer <token>`. |
| My profile | GET /api/users/me – returns current user; response cached for 5 minutes. |
| Create role | POST /api/roles – admin only; e.g. MANAGER, SUPER_USER. |
| Assign roles | POST /api/users/{userId}/roles – admin only; add roles to a user. |
| Admin stats | GET /api/admin/stats – admin only; total users and last login times. |

---

## Security

- Passwords hashed with BCrypt; never returned in API.
- Stateless JWT authentication; token includes user id, email, and roles.
- Admin endpoints protected with `@PreAuthorize("hasRole('ADMIN')")`.
- Validation on all inputs; duplicate email/role and not-found cases return clear error codes.

---

## Events (Message Broker)

On **registration** and **login**, the app publishes events to RabbitMQ (queues: `user.registered`, `user.loggedin`) for downstream systems. Failure to publish is logged but does not affect the API response.

---

## How to Run

- **Local**: Java 17, Maven, MySQL (and optionally RabbitMQ). See [README.md](README.md).
- **Docker**: `docker-compose up` – starts MySQL, RabbitMQ, and the app.

API docs: **Swagger UI** at `/swagger-ui.html` when the app is running.
