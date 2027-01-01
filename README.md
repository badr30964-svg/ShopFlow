# ShopFlow

**A Full-Stack Inventory and Sales Management System**

ShopFlow is a multi-platform inventory and sales management system designed to help businesses manage products, stock, warehouses, sales, customers, suppliers, and related operations.

The project is organized as a Monorepo containing the backend, web frontend, database resources, and Flutter applications.

## Project Components

| Component | Technology | Directory |
|---|---|---|
| Backend | Java, Spring Boot | `backend/` |
| Web Frontend | React, Vite, JavaScript | `frontend/` |
| Database | PostgreSQL | `database/` |
| Mobile & Desktop Applications | Flutter, Dart | `flutter/` |
| Project Documentation | Markdown | `docs/` |

## Repository Structure

```text
ShopFlow/
├── backend/
├── frontend/
├── flutter/
├── database/
├── docs/
├── .gitignore
└── README.md
```

## Technology Stack

### Backend
- Java
- Spring Boot
- Spring Data JPA
- Spring Security
- Maven

### Frontend
- React
- JavaScript
- Vite

### Database
- PostgreSQL
- SQL
- Flyway database migrations

### Mobile & Desktop
- Flutter
- Dart

## Documentation

Project documentation is maintained in the `docs/` directory and component-specific README files.

| Document | Description |
|---|---|
| `docs/frontend-conventions.md` | Frontend coding conventions |
| `docs/git-workflow.md` | Git workflow and commit conventions |
| `database/README.md` | Database setup, scripts, and migration guidelines |

## Development Workflow

ShopFlow follows a structured development process:

1. Requirements and task organization using Jira.
2. Development in separate Git branches.
3. Implementation and testing of individual tasks.
4. Review and validation before merging changes into `main`.

For more details, see [Git Workflow & Commit Conventions](docs/git-workflow.md).

## Repository Guidelines

- Keep the `main` branch stable.
- Follow the established branch naming convention.
- Use Conventional Commits.
- Follow component-specific coding conventions.
- Never commit passwords, API keys, tokens, or private credentials.
- Keep generated files and local configuration out of version control.

## Project Status

ShopFlow is built and released. Version 1.0.0 covers the full workflow: authentication and roles, products and categories, inventory and warehouses, point of sale and sales, customers and payments, suppliers and purchasing, returns, taxes and costing, offline sales with synchronisation, reports, and settings with an audit log. The backend test suite, the Flutter tests and the web build all pass, and every release is produced by the pipeline in `.github/workflows/ci.yml`.

Two limits worth stating plainly:

- The Windows installer has not been run on a real Windows machine yet. It builds in CI and the packaged backend and client flow have been driven end to end on Linux, but the installer UI, the Windows service and the uninstall still need a click-through on Windows.
- This is a working application, not a production-hardened one. It has no deployment hardening, no backup routine and no load testing.

## License

Proprietary. Copyright (c) 2027 Ahmed Badr, all rights reserved. The source is published so it can be read and reviewed; it may not be copied, modified, redistributed or used commercially without written permission. See [LICENSE](LICENSE).

## Screenshots

| | |
| --- | --- |
| ![Sign in](docs/screenshots/01-login.png) | ![Dashboard](docs/screenshots/02-dashboard.png) |
| ![Point of sale](docs/screenshots/03-point-of-sale.png) | ![Receipt](docs/screenshots/04-receipt.png) |
| ![Reports](docs/screenshots/05-reports.png) | ![Products](docs/screenshots/06-products.png) |

## Desktop install

The Windows installer is self-contained: it ships the Flutter client, the backend, a Java runtime and an embedded PostgreSQL, so a clean machine needs nothing installed first. It creates and starts a `ShopFlowBackend` service and keeps the database in `%LOCALAPPDATA%\ShopFlow\data`. Both the API and the database listen on `127.0.0.1` only.

The first run seeds a starter catalogue and two demo accounts:

| Account | Password | Role |
| --- | --- | --- |
| `manager@shopflow.local` | `ShopFlow123!` | MANAGER |
| `cashier@shopflow.local` | `ShopFlow123!` | CASHIER |

These are demo credentials, printed here so the installer can be tried immediately. Change both passwords from the Users screen after the first sign-in, and do not carry them into a shop that holds real data. A server deployment does not seed them at all; it uses the `desktop` profile only for the desktop build.

## Configuration

The backend reads its database connection and signing secret from the environment:

| Variable | Purpose |
| --- | --- |
| `DB_URL` | JDBC URL, defaults to `jdbc:postgresql://localhost:5432/shop_flow_db` |
| `DB_USERNAME` | database user, defaults to `postgres` |
| `DB_PASSWORD` | database password, required |
| `JWT_SECRET` | base64 signing secret for access tokens, required |

Generate a signing secret with a cryptographically secure source rather than typing one:

```bash
openssl rand -base64 48
```

Keep that value out of the repository and out of any committed configuration file. Set it once per environment, and rotate it by issuing a new value and restarting the backend, which invalidates every existing access token.
