ShopFlow Database

Overview

The ShopFlow database is built using PostgreSQL.

This directory contains the database schema snapshot, initial reference data, and verification scripts required to set up and validate the database.

Database schema changes are managed using Flyway migrations in the Spring Boot backend.

Technology Stack

- PostgreSQL 18
- SQL
- pg_dump
- psql
- Flyway

Directory Structure

database/
├── schema.sql
├── seeds/
│   └── 01_reference_data.sql
├── tests/
│   └── 01_database_verification.sql
└── README.md

Flyway migration files are stored separately in:

backend/
└── src/
    └── main/
        └── resources/
            └── db/
                └── migration/

Prerequisites

- PostgreSQL installed.
- PostgreSQL command-line tools ("psql", "createdb").
- Java and Maven available for running the backend.
- Access to a PostgreSQL server.

Database Configuration

Database name:

"shop_flow_db"

Default local connection:

- Host: "localhost"
- Port: "5432"

Configure your own PostgreSQL username and credentials locally.

The backend reads the database password from the "DB_PASSWORD" environment variable.

Never commit actual credentials to the repository.

Setup Instructions

1. Create the Database

CREATE DATABASE shop_flow_db;

Alternatively, use:

createdb -U postgres shop_flow_db

2. Import the Database Schema

psql -U postgres -d shop_flow_db -f database/schema.sql

The schema snapshot contains the application's database tables, constraints, indexes, functions, and triggers.

It excludes Flyway's internal schema history table.

3. Import Initial Reference Data

psql -U postgres -d shop_flow_db -f database/seeds/01_reference_data.sql

4. Verify the Database

psql -U postgres -d shop_flow_db -v ON_ERROR_STOP=1 -f database/tests/01_database_verification.sql

Expected result:

NOTICE: ShopFlow database verification passed successfully!
DO

Database Migration Management

ShopFlow uses Flyway to manage database schema changes.

Migration location:

"backend/src/main/resources/db/migration/"

Baseline Configuration

The current Flyway configuration uses:

- "baseline-on-migrate: true"
- "baseline-version: 1"

Existing databases are initialized with Flyway Baseline Version 1.

The first actual migration must therefore start at Version 2.

Migration Naming Convention

Use the following naming convention:

V2__migration_description.sql
V3__migration_description.sql
V4__migration_description.sql

Example:

V2__create_initial_entities.sql

Important Migration Rules

- Never modify an already-applied migration.
- Create a new migration for every subsequent schema change.
- Migration version numbers must be unique and sequential.
- Do not manually modify "flyway_schema_history".
- Keep "schema.sql" updated as the reference snapshot of the current database structure.
- Do not treat "schema.sql" as a Flyway migration.

Database Components

The database includes:

- User management
- Categories and products
- Warehouses and inventory
- Inventory movements
- Sales and sale items
- Customers and payments
- Suppliers and purchases
- Supplier payments
- Audit logs

The inventory movement logic uses a PostgreSQL function and trigger to process inventory movements.

Initial Reference Data

The initial seed data includes:

- Electronics
- Food
- Clothing
- Main warehouse

Important Notes

- Never commit database passwords or credentials.
- Do not include production customer or transaction data in seed files.
- Keep the schema snapshot and seed files synchronized with database changes.
- Run database verification after schema modifications.
- Use a separate test database when validating setup scripts.
- Flyway manages database version history automatically through the backend.
- The first actual migration is Version 2 because Version 1 is reserved for the existing database baseline.