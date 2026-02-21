# Submission Guidelines – Visitly Backend Assignment

This document summarizes how the project meets the submission requirements and how to push it to GitHub.

---

## Requirements Checklist

| Requirement | Status |
|-------------|--------|
| Push to public or private GitHub repository | See steps below |
| README with setup (local + Docker) | In [README.md](README.md) – Quick Start |
| README with database schema / migrations | In [README.md](README.md) – "Database schema and migrations" |
| README with design decisions and assumptions | In [README.md](README.md) – "Design decisions and assumptions" |
| Start with `./mvnw spring-boot:run` **or** `docker-compose up` | Both work. Maven wrapper (`mvnw`, `mvnw.cmd`, `.mvn/wrapper/`) is included. |

---

## How to Push to GitHub

### 1. Create a new repository on GitHub

- Go to https://github.com/new
- Repository name: e.g. `visitly-backend` or `visitly-user-management`
- Choose **Public** or **Private**
- Do **not** add a README, .gitignore, or license (we already have these in the project)
- Click **Create repository**

### 2. Initialize Git and push (from your machine)

Open a terminal in the **project folder** (where `pom.xml` and `docker-compose.yml` are):

```bash
cd /Users/rajatsingh/Downloads/VisitlyProject/VisitlyBackendProject

# Initialize Git (if not already)
git init

# Add all files
git add .

# First commit
git commit -m "Visitly Backend - User Management with RBAC (assignment submission)"

# Add your GitHub repo as remote (replace with your actual repo URL)
git remote add origin https://github.com/YOUR_USERNAME/visitly-backend.git

# Push (main branch)
git branch -M main
git push -u origin main
```

If the repo already had a `git init`, just ensure everything is committed and push:

```bash
git add .
git status
git commit -m "Visitly Backend - assignment submission"
git remote add origin https://github.com/YOUR_USERNAME/visitly-backend.git
git push -u origin main
```

---

## What Evaluators Will See

- **README.md** – Quick start (Docker + local), database schema, design decisions, API table, tests, project structure.
- **Swagger UI** – After starting the app: http://localhost:8080/swagger-ui.html
- **Postman** – Collection in `postman/Visitly-API.postman_collection.json`
- **Tests** – `./mvnw test` or `mvn test` (after wrapper is added, or with local Maven)

---

## Evaluation Criteria (from assignment)

| Criteria | Where it’s covered |
|----------|--------------------|
| Code structure and architecture (25%) | Layered packages: controller → service → repository; clear separation. |
| Correctness and feature completion (20%) | All required endpoints; validation; events on register/login. |
| Security – JWT, RBAC, hashing (20%) | BCrypt, JWT with roles, `@PreAuthorize` for admin. |
| Clean code and modularity (15%) | DTOs, MapStruct, validation, logging, exception handling. |
| Testing (10%) | Unit tests (services, JWT); integration tests (auth + admin). See [TEST_CASES.md](TEST_CASES.md). |
| DevOps – Docker, Swagger (10%) | Dockerfile, docker-compose, SpringDoc/Swagger. |

---

## Share with interviewer

Send the **GitHub repository URL** and mention:

- Run with **`docker-compose up`** (then open http://localhost:8080/swagger-ui.html).
- Or with **`./mvnw spring-boot:run`** after generating the wrapper or using `mvn spring-boot:run` with Maven installed (and MySQL + optional RabbitMQ running locally).
- Default admin: `admin@visitly.io` / `Admin@123`.
