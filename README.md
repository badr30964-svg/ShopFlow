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

ShopFlow is currently under development.

Features and components are being implemented incrementally according to the project requirements and development plan.

## License

No license has been specified yet.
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
