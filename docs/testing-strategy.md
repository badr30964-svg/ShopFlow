# ShopFlow Testing Strategy

## 1. Purpose

This document defines how ShopFlow is tested, at which levels, what counts as done for a feature, and how the tests are run.

## 2. Test Levels

| Level | What it covers | Where it lives |
|---|---|---|
| Unit tests | Business rules with mocked collaborators: pricing, tax, totals, validation rules, token handling | `backend/src/test/java/.../features/*ServiceTest.java`, `*CalculationTest.java` |
| Web slice tests | Controller contracts: status codes, response envelope, request validation | `*ControllerTest.java` using `@WebMvcTest` |
| Integration tests | Real HTTP through MockMvc, real PostgreSQL, real Flyway migrations, real security filters | `*IntegrationTest.java` using `@SpringBootTest` |
| Workflow tests | A whole business flow end to end across modules | `*IntegrationTest.java` with multiple modules |
| Client tests | React component and flow tests, Flutter widget tests | `frontend/`, `flutter/test/` |

## 3. Rules

1. A feature is not done until its tests run green. Reading code is not testing.
2. Every module carries an access-control test: a cashier token that must receive 403 on manager endpoints, and a manager token that must succeed.
3. Integration tests use the real database, not an in-memory substitute, because the schema, the constraints, and the inventory trigger are part of the behaviour under test.
4. Tests clean up after themselves: each integration test removes what it created, keyed by its own SKU, warehouse name, or email domain, so the suite can run repeatedly against the same database.
5. Nothing in a test may depend on the order of another test.

## 4. Coverage of Critical Behaviour

- Authentication: login, refresh, logout, inactive accounts, role claims.
- Access control: every endpoint class, anonymous and both roles.
- Inventory: the database trigger, insufficient stock, manager-approved negative stock, transfers.
- Sales: pricing from the catalogue, totals, tax, discounts, confirmation and stock deduction.
- Payments: partial payments, overpayment refusal, outstanding balances.
- Purchasing: order status workflow, partial receipts, cost update, supplier returns.
- Returns: eligibility, approval workflow, restocking.
- Offline: idempotent sync by client transaction id, conflict reporting.
- Reports: aggregates checked against a known sale.
- Settings and audit: validation, change tracking, audit entries.

## 5. Security and Access-Control Testing

For each module the suite asserts:

- No token: `401 Unauthorized`.
- Cashier token on a manager endpoint: `403 Forbidden`.
- Manager token on the same endpoint: success.
- Inactive user: cannot log in and cannot use an existing token.

## 6. Running the Tests

```bash
cd backend
./mvnw test
```

The suite needs a PostgreSQL database named `shop_flow_migration_test` and the `DB_PASSWORD` environment variable, exactly as the application does.

## 7. Release Quality Gate

A release candidate must have:

- The full backend suite green.
- The frontend build and lint clean.
- The Flutter analyzer clean and widget tests green.
- The database migrations applied from an empty database without error.
- A manual pass through the POS flow: login, sell, take payment, print receipt.
