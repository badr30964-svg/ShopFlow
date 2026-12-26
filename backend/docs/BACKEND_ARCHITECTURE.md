ShopFlow Backend Architecture

1. Overview

ShopFlow backend follows a feature-oriented layered architecture using Java and Spring Boot.

The architecture organizes the code by business features while separating responsibilities into distinct layers.

The goal is to keep the code maintainable, testable, and ready for future modules without introducing unnecessary complexity.

2. Package Structure

com.example.shopflow
├── config
├── features
│   └── product
│       ├── application
│       ├── domain
│       ├── infrastructure
│       └── presentation
└── shared
├── exception
├── response
└── validation

config

Contains application-wide configuration classes, such as:

- OpenAPI configuration.
- Security configuration.
- Other shared framework configurations when needed.

features

Contains independent business features.

Each feature has its own package and internal layers.

Examples of future features:

- product
- inventory
- sales
- customer
- supplier
- purchasing

shared

Contains reusable components shared across multiple features.

- "exception": Custom exceptions and centralized exception handling.
- "response": Standard API response models.
- "validation": Reusable validation components when needed.

3. Layer Responsibilities

Presentation Layer

Package: "presentation"

Responsibilities:

- Expose REST API endpoints.
- Receive and validate HTTP requests.
- Delegate operations to the application layer.
- Return appropriate HTTP responses.

Typical components:

- REST Controllers.
- Request and response DTOs when appropriate.

Application Layer

Package: "application"

Responsibilities:

- Coordinate application use cases.
- Control the flow of operations.
- Coordinate interactions between the domain and infrastructure layers.

Typical components:

- Application Services.
- Use Case implementations.

Domain Layer

Package: "domain"

Responsibilities:

- Represent core business concepts.
- Contain business rules and domain logic.
- Avoid direct dependencies on web and persistence frameworks where practical.

Typical components:

- Domain models.
- Business rules.
- Domain-specific interfaces when needed.

Infrastructure Layer

Package: "infrastructure"

Responsibilities:

- Implement persistence and external integration details.
- Handle database access.
- Provide implementations for required interfaces.

Typical components:

- Spring Data repositories.
- Persistence adapters.
- External service adapters when needed.

4. Naming Conventions

The following naming conventions should be used:

Component| Convention| Example
Controller| "*Controller"| "ProductController"
Service| "*Service"| "ProductService"
Repository| "*Repository"| "ProductRepository"
Entity| Singular business name| "Product"
Request DTO| "*Request"| "CreateProductRequest"
Response DTO| "*Response"| "ProductResponse"
Configuration| "*Config"| "OpenApiConfig"
Custom Exception| Descriptive name ending in "Exception"| "ResourceNotFoundException"

Names should be descriptive and consistent across features.

5. Dependency Direction

The architecture follows these dependency guidelines:

- Presentation depends on the application layer.
- Application coordinates domain operations.
- Infrastructure provides technical implementations required by the application.
- Domain should not depend on presentation or infrastructure frameworks.
- Shared components should remain generic and reusable.

Dependencies should be introduced only when required by actual use cases.

6. Architecture Principles

- Organize code by business feature.
- Keep responsibilities separated between layers.
- Avoid unnecessary abstractions and empty implementations.
- Reuse shared components when appropriate.
- Keep business logic independent of HTTP concerns.
- Design new features to follow the same architectural structure.

7. Future Feature Structure

New business features should follow the same structure when their complexity requires it:

features
└── inventory
├── application
├── domain
├── infrastructure
└── presentation

Packages should be created as needed rather than filling every layer with placeholder classes.

8. Scope

This architecture defines the backend organization and responsibilities.

It does not implement business functionality for products, inventory, sales, purchasing, or other modules. These will be implemented in their respective development tasks.