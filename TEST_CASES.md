# Test Cases – Visitly User Management API

This document lists the automated test cases used to verify the API. All tests run with `./mvnw test` (no MySQL or RabbitMQ required; tests use H2 and disabled broker).

---

## Unit Tests

| ID | Scenario | Method / Component | Condition | Expected | File |
|----|----------|--------------------|-----------|----------|------|
| U1 | User registration success | `UserService.register()` | Valid request, email not exists | User saved, USER role assigned, event published, UserResponse returned | UserServiceTest |
| U2 | User registration duplicate email | `UserService.register()` | Email already exists | DuplicateEmailException, no save, no event | UserServiceTest |
| U3 | Assign roles success | `UserService.assignRoles()` | Valid userId and role names | User updated, UserResponse returned | UserServiceTest |
| U4 | Assign roles user not found | `UserService.assignRoles()` | Unknown userId | ResourceNotFoundException | UserServiceTest |
| U5 | Assign roles role not found | `UserService.assignRoles()` | Unknown role name(s) | ResourceNotFoundException | UserServiceTest |
| U6 | Login success | `AuthService.login()` | Valid email and password | AuthResponse with token, type=Bearer, event published | AuthServiceTest |
| U7 | Login user not found | `AuthService.login()` | Unknown email | InvalidCredentialsException, no event | AuthServiceTest |
| U8 | Login wrong password | `AuthService.login()` | Wrong password | InvalidCredentialsException, no token, no event | AuthServiceTest |
| U9 | JWT generate token | `JwtUtil.generateToken()` | Valid user | Non-blank token | JwtUtilTest |
| U10 | JWT contains email and roles | `JwtUtil` | Valid user | extractEmail and claims contain correct data | JwtUtilTest |
| U11 | JWT valid token | `JwtUtil.isTokenValid()` | Valid token | true | JwtUtilTest |
| U12 | JWT expired token | `JwtUtil.isTokenValid()` | Expired token | false | JwtUtilTest |
| U13 | JWT malformed token | `JwtUtil.isTokenValid()` | Invalid string | false | JwtUtilTest |
| U14 | Role create success | `RoleService.createRole()` | New role name | Role saved and returned | RoleServiceTest |
| U15 | Role create duplicate | `RoleService.createRole()` | Role name already exists | DuplicateRoleException | RoleServiceTest |

---

## Integration Tests (API)

| ID | Scenario | Endpoint | Condition | Expected | File |
|----|----------|----------|-----------|----------|------|
| I1 | Register success | POST /api/users/register | Valid JSON body | 201, user in response, roles include USER | AuthControllerIT |
| I2 | Register duplicate email | POST /api/users/register | Email already in DB | 409, code DUPLICATE_EMAIL | AuthControllerIT |
| I3 | Register validation error | POST /api/users/register | Empty or invalid body | 400, code VALIDATION_ERROR | AuthControllerIT |
| I4 | Login success | POST /api/users/login | Valid credentials | 200, token and type=Bearer | AuthControllerIT |
| I5 | Login wrong password | POST /api/users/login | Wrong password | 401, code INVALID_CREDENTIALS | AuthControllerIT |
| I6 | Get profile with token | GET /api/users/me | Valid JWT in Authorization | 200, user profile (email, roles) | AuthControllerIT |
| I7 | Get profile without token | GET /api/users/me | No Authorization header | 401 | AuthControllerIT |
| I8 | Admin stats without token | GET /api/admin/stats | No token | 401 | AdminControllerIT |
| I9 | Admin stats with USER role | GET /api/admin/stats | JWT with USER only | 403 | AdminControllerIT |
| I10 | Admin stats with ADMIN role | GET /api/admin/stats | JWT with ADMIN | 200, totalUsers present | AdminControllerIT |
| I11 | Create role with USER role | POST /api/roles | JWT with USER only | 403 | AdminControllerIT |
| I12 | Create role with ADMIN role | POST /api/roles | JWT with ADMIN, body {"name":"MANAGER"} | 201, role name in response | AdminControllerIT |
| I13 | Assign roles with USER role | POST /api/users/{userId}/roles | JWT with USER only | 403 | AdminControllerIT |
| I14 | Assign roles with ADMIN role | POST /api/users/{userId}/roles | JWT with ADMIN, valid userId and roleNames | 200, updated user with roles | AdminControllerIT |

---

## How to Run

```bash
./mvnw test
```

- Unit tests: `src/test/java/.../unit/`
- Integration tests: `src/test/java/.../integration/`
- Test profile uses H2 in-memory DB and disables RabbitMQ so no external services are needed.
