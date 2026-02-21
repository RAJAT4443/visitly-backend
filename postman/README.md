# Postman Collection

## Setup

1. Import `Visitly-API.postman_collection.json` into Postman.
2. Set collection variables (or use defaults):
   - **baseUrl**: `http://localhost:8080` (or your server URL)
   - **token**: Leave empty initially; after **Login**, copy the `token` from the response and paste it into this variable (or set at environment level).

## Flow

1. **Register** – Create a user (or use seeded admin: `admin@visitly.io` / `Admin@123`).
2. **Login** – Get the JWT and set the collection variable `token`.
3. **Get current user (me)** – Call with Bearer token.
4. **Create role** / **Assign roles** / **Get admin stats** – Require a user with ADMIN role.

## Default admin (from data.sql)

- Email: `admin@visitly.io`
- Password: `Admin@123`
- Role: ADMIN

Use **Login** with these credentials to get a token for admin-only endpoints.
