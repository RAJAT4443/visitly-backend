# Docker Guide – Testing the Visitly API

A step-by-step guide to run and verify the APIs using Docker (no Java or MySQL installed on your machine).

---

## 1. Prerequisites

You need **Docker** and **Docker Compose** on your machine.

### Install Docker (includes Docker Compose on most setups)

- **Windows / Mac:** Install **Docker Desktop**  
  - Download: https://www.docker.com/products/docker-desktop/  
  - After install, start Docker Desktop and wait until it says it’s running.

- **Linux:** Install Docker Engine and Docker Compose plugin  
  - https://docs.docker.com/engine/install/  
  - https://docs.docker.com/compose/install/

### Check that Docker is ready

Open a terminal and run:

```bash
docker --version
docker compose version
```

You should see version numbers (e.g. `Docker version 24.x` and `Docker Compose version v2.x`). If you get “command not found”, Docker is not installed or not in your PATH.

---

## 2. Start the application with Docker

**1.** Open a terminal.

**2.** Go to the project folder (where `docker-compose.yml` is):

```bash
cd /Users/rajatsingh/Downloads/VisitlyProject/VisitlyBackendProject
```

**3.** Start everything (MySQL + RabbitMQ + Spring Boot app). The first time will download images and build the app, so it can take a few minutes:

```bash
docker compose up --build
```

**4.** Wait until you see something like:

```text
visitly-app  | Started VisitlyBackendApplication in X.XXX seconds
```

That means the API is up. Leave this terminal open; closing it will stop the containers.

---

## 3. Verify the APIs

### Option A: Swagger UI (easiest)

1. Open a browser and go to: **http://localhost:8080/swagger-ui.html**
2. You’ll see all endpoints. You can try them from the browser:
   - **POST /api/users/register** – register a user
   - **POST /api/users/login** – login (get a token)
   - **GET /api/users/me** – use “Authorize” and paste the token, then “Try it out”

### Option B: Postman

1. Import the collection: `postman/Visitly-API.postman_collection.json`
2. Set **baseUrl** to `http://localhost:8080` (already default in the collection)
3. **Register** → **Login** → copy the `token` from the login response into the collection variable **token**
4. Call **Get current user (me)**, **Create role**, **Assign roles**, **Get admin stats** (admin user below)

### Option C: curl (terminal)

**Register a user:**

```bash
curl -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d '{"username":"john","email":"john@example.com","password":"secret123"}'
```

You should get **201** and a JSON body with `id`, `username`, `email`, `roles`.

**Login:**

```bash
curl -X POST http://localhost:8080/api/users/login \
  -H "Content-Type: application/json" \
  -d '{"email":"john@example.com","password":"secret123"}'
```

You should get **200** and a JSON with `token` and `type: "Bearer"`.

**Get your profile** (replace `YOUR_TOKEN` with the token from login):

```bash
curl http://localhost:8080/api/users/me \
  -H "Authorization: Bearer YOUR_TOKEN"
```

You should get **200** and your user profile.

### Default admin user (for admin-only APIs)

The app seeds an admin user. You can use it to try admin endpoints:

- **Email:** `admin@visitly.io`  
- **Password:** `Admin@123`  

Login with this user, use the returned token in the **Authorization: Bearer &lt;token&gt;** header, then call:

- **GET** http://localhost:8080/api/admin/stats  
- **POST** http://localhost:8080/api/roles (body: `{"name":"MANAGER"}`)  
- **POST** http://localhost:8080/api/users/1/roles (body: `{"roleNames":["ADMIN"]}`)

---

## 4. Quick checklist

| Step | What to do | Expected |
|------|------------|----------|
| 1 | `docker compose up --build` | Containers start; log shows “Started VisitlyBackendApplication” |
| 2 | Open http://localhost:8080/swagger-ui.html | Swagger page loads |
| 3 | POST /api/users/register (e.g. from Swagger or curl) | 201, user JSON |
| 4 | POST /api/users/login with same email/password | 200, `token` in response |
| 5 | GET /api/users/me with `Authorization: Bearer <token>` | 200, profile JSON |
| 6 | Login as admin@visitly.io, then GET /api/admin/stats | 200, `totalUsers` etc. |

If all of these work, your APIs are running and reachable.

---

## 5. Useful Docker commands

| Command | What it does |
|--------|----------------|
| `docker compose up --build` | Build (if needed) and start all services. Logs in the same terminal. |
| `docker compose up --build -d` | Same, but run in background (“detached”). |
| `docker compose down` | Stop and remove the containers (data in MySQL is in a volume and can persist). |
| `docker compose ps` | List running containers (mysql, rabbitmq, app). |
| `docker compose logs app` | Show only the Spring Boot app logs. |

---

## 6. Common issues

**“Port 8080 is already in use”**  
Something else is using 8080. Stop that program or change the app port in `docker-compose.yml` (e.g. `"8081:8080"` so you use http://localhost:8081).

**“Port 3306 is already in use”**  
MySQL (or another DB) is already running on your machine. Stop it, or in `docker-compose.yml` change MySQL to something like `"3307:3306"` and leave the app’s `SPRING_DATASOURCE_URL` as `mysql:3306` (inside Docker the app still talks to the container on 3306).

**“Cannot connect to the Docker daemon”**  
Docker is not running. Start **Docker Desktop** (Windows/Mac) or the Docker service (Linux).

**First run is very slow**  
First time, Docker downloads MySQL and RabbitMQ images and builds the app. Later runs are much faster.

**App container exits with an error**  
Run `docker compose logs app` to see the error. Often it’s “database not ready” – the app waits for MySQL health check; if it still fails, try `docker compose down` and then `docker compose up --build` again.

---

## 7. Summary

1. Install Docker (Docker Desktop on Windows/Mac).
2. In the project folder run: `docker compose up --build`.
3. When you see “Started VisitlyBackendApplication”, open http://localhost:8080/swagger-ui.html.
4. Test Register → Login → Get profile (and admin endpoints with admin@visitly.io).
5. Stop with `Ctrl+C` in the same terminal, or `docker compose down`.

That’s enough to test all your APIs with Docker.
