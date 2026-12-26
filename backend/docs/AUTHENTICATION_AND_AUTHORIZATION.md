ShopFlow Authentication and Authorization

1. Overview

ShopFlow uses stateless token authentication. A user signs in with an email and password, receives a short-lived access token and a long-lived refresh token, and calls protected endpoints with the access token.

The implementation lives in `features/authentication` and `features/user`.

2. Authentication Flow

1. `POST /api/v1/auth/login` receives an email and a password.
2. The user is looked up by email. Missing, inactive, or wrong-password accounts all return `401 Unauthorized` with the same message, so the response does not reveal which part failed.
3. The password is verified against the stored BCrypt hash.
4. An access token is generated and a refresh token is created and stored as a hash.
5. The response contains the access token, the refresh token, the token type, and the authenticated user.
6. `POST /api/v1/auth/refresh` exchanges a valid refresh token for a new access token.
7. `POST /api/v1/auth/logout` revokes the refresh token.

Access tokens are never stored on the server. Refresh tokens are stored as SHA-256 hashes, so a database leak does not expose usable tokens.

3. Password Security Standards

- Passwords are hashed with BCrypt through the application `PasswordEncoder`. Plain passwords are never stored, logged, or returned.
- A password must be between 8 and 72 characters. The upper bound matches the BCrypt input limit.
- Passwords are never included in any response body.
- Changing a password through `PATCH /api/v1/users/{id}/password` stores a new hash immediately. Existing refresh tokens stay valid until they expire or are revoked.
- Passwords are never written to application logs, audit records, or error messages.

4. Role-Based Access Control

Two roles are supported:

Role | Purpose
MANAGER | Full access: users, products, inventory, purchasing, sales, reports, settings, audit logs.
CASHIER | Day-to-day selling: sales, customers, payments, product and stock lookups.

Rules:

- The role is stored on the user record and is carried in the access token as the `role` claim.
- The token role is mapped to the Spring Security authority `ROLE_<role>`.
- Method-level rules use `@PreAuthorize`. Administrative endpoints require `hasRole('MANAGER')`.
- Role changes take effect on the next login, because the role is read from the token.

5. JWT Token Management Standards

- Algorithm: HS256 with a Base64-encoded secret of at least 256 bits, configured through `app.security.jwt.secret`.
- Claims: `iss` (configured issuer), `sub` (user id), `iat`, `exp`, `role`.
- Access token lifetime: 15 minutes by default (`app.security.jwt.access-token-expiration`).
- Refresh token lifetime: 7 days. Tokens are random 256-bit values, stored hashed, and revoked on logout.
- A refresh token is rejected when it is unknown, revoked, expired, or belongs to an inactive user.
- Tokens are sent in the `Authorization: Bearer <token>` header. Sessions are stateless; the server keeps no session state.

6. User Account Status Rules

- A new user is active by default.
- An inactive user cannot log in, cannot refresh a token, and cannot use an existing access token: the authenticated user is re-checked on every request that needs the acting user, and inactive accounts are rejected.
- Deactivation is a status change, never a deletion, so sales, inventory movements, and audit records keep their user reference.
- A manager cannot deactivate their own account.
- An inactive user can be reactivated by a manager.

7. Protected Endpoint Access Rules

- Public endpoints: `POST /api/v1/auth/login`, `POST /api/v1/auth/refresh`, `POST /api/v1/auth/logout`, `/actuator/health`, and the OpenAPI and Swagger UI paths.
- Every other endpoint requires a valid access token.
- A missing or invalid token returns `401 Unauthorized` in the standard error structure.
- An authenticated user without the required role receives `403 Forbidden` in the standard error structure.
- Authorization is enforced on the server. Client-side role handling only hides controls; it is never the access rule.

8. User Provisioning Rules

- Only a manager can create, update, deactivate, or reset the password of a user.
- The email address is the login identifier. It is trimmed, lowercased, and must be unique; a duplicate returns `409 Conflict`.
- A new user is created with an explicit role. When no role is given, `CASHIER` is applied.
- Passwords are set by the manager at creation and can be reset at any time; users cannot self-register.
- Accounts are deactivated instead of deleted, preserving historical references.
