ShopFlow API Documentation Standards

1. Overview

This document defines the standards for documenting ShopFlow REST APIs.

The objective is to ensure that API endpoints are clearly documented, easy to understand, test, and integrate with frontend and mobile applications.

All backend modules must follow the documentation standards defined in this document.

2. Documentation Tools

ShopFlow uses the following tools for API documentation:

- OpenAPI: Defines and describes REST API specifications.
- Swagger UI: Provides an interactive interface for viewing and testing documented API endpoints.

OpenAPI documentation is configured in the backend using the existing Springdoc OpenAPI integration.

API documentation must remain consistent with the actual backend implementation.

3. Endpoint Documentation

Every API endpoint must have a clear and meaningful description.

Endpoint documentation must include:

- Endpoint summary.
- Endpoint description when additional clarification is needed.
- HTTP method.
- API path.
- Expected operation.
- Request parameters, when applicable.
- Expected responses.
- Possible error responses.

Endpoint paths must follow the naming conventions defined in "API_STANDARDS.md".

Example:

GET /api/v1/products/{id}

Summary:

Retrieve a product by its ID.

Description:

Returns the details of an existing product identified by the provided ID.

4. Request Documentation

Request documentation must describe all inputs required by an endpoint.

4.1 Path Parameters

Path parameters must include:

- Parameter name.
- Data type.
- Description.
- Whether the parameter is required.

Example:

GET /api/v1/products/{id}

Parameter| Type| Required| Description
id| Long| Yes| Unique product identifier

4.2 Query Parameters

Query parameters must be documented when an endpoint uses them.

Documentation should include:

- Parameter name.
- Data type.
- Description.
- Required or optional status.
- Default value when applicable.
- Allowed values or constraints when applicable.

Example:

GET /api/v1/products?page=0&size=20

Parameter| Type| Required| Default| Description
page| Integer| No| 0| Zero-based page index
size| Integer| No| 20| Number of records per page

Pagination rules must follow "API_STANDARDS.md".

4.3 Request Body

Endpoints that accept a request body must document:

- Request body structure.
- Field names.
- Data types.
- Required and optional fields.
- Validation constraints.
- Relevant descriptions.

Example:

{
"name": "Laptop",
"price": 15000
}

Request examples must represent valid request data whenever possible.

Validation constraints must remain consistent with the actual request DTOs and validation rules.

5. Response Documentation

Every endpoint must document its expected successful responses.

Documentation must include:

- HTTP status code.
- Response description.
- Response body structure when applicable.
- Relevant response fields.
- Data types.
- Response examples when useful.

5.1 Standard Success Response

Successful responses containing a response body must follow the shared "ApiResponse<T>" structure.

The documented structure includes:

- "success": Indicates whether the operation succeeded.
- "message": Describes the operation result.
- "data": Contains the returned data.
- "timestamp": Indicates when the response was generated.
- "path": Contains the requested API path.

Example:

{
"success": true,
"message": "Product retrieved successfully",
"data": {
"id": 1,
"name": "Laptop"
},
"timestamp": "2026-12-04T12:00:00Z",
"path": "/api/v1/products/1"
}

5.2 HTTP Status Codes

Document the expected HTTP status codes for each endpoint.

Common examples include:

- "200 OK": Successful request.
- "201 Created": Resource successfully created.
- "204 No Content": Successful request without a response body.
- "400 Bad Request": Invalid request.
- "401 Unauthorized": Authentication required or failed.
- "403 Forbidden": Access denied.
- "404 Not Found": Resource not found.
- "409 Conflict": Resource conflict.
- "500 Internal Server Error": Unexpected server error.

A "204 No Content" response must not contain a response body.

Not every endpoint needs to use every status code. Document only the responses that are applicable to its behavior.

6. Error Documentation

API documentation must describe the possible error responses for each endpoint.

Error documentation should include:

- HTTP status code.
- Error description.
- Response structure.
- Relevant error fields.
- Validation details when applicable.

All API errors must follow the shared "ApiErrorResponse" structure.

The standard error response includes:

- "success": Indicates that the request failed.
- "message": Describes the error.
- "status": HTTP status code.
- "errors": Additional error details, including field errors when applicable.
- "timestamp": Indicates when the response was generated.
- "path": Contains the requested API path.

Error documentation must not expose:

- Stack traces.
- Internal exception details.
- Database credentials.
- Sensitive system information.

Validation error documentation must remain consistent with "API_VALIDATION_STANDARDS.md".

7. Request and Response Examples

Request and response examples should be included whenever they improve understanding of an endpoint.

Examples should:

- Use realistic sample values.
- Follow the actual request and response structures.
- Represent valid request data where appropriate.
- Demonstrate important response scenarios.
- Avoid real credentials or sensitive information.

Examples should be updated whenever the corresponding API contract changes.

Examples are illustrative and must not contradict the actual implementation.

8. Authentication and Authorization Documentation

Endpoints that require authentication or specific permissions must document their security requirements.

When applicable, endpoint documentation must specify:

- Whether authentication is required.
- The required authentication scheme.
- Required roles or permissions, when applicable.
- Possible authentication errors.
- Possible authorization errors.

Common authentication-related responses include:

- "401 Unauthorized": Authentication is missing or invalid.
- "403 Forbidden": The authenticated user does not have the required permission.

OpenAPI security definitions and requirements should be used to describe the applicable authentication mechanism.

Authentication documentation must reflect the approved ShopFlow security implementation.

Do not document an authentication mechanism or permission requirement that has not been implemented or formally approved.

9. OpenAPI Documentation Conventions

OpenAPI annotations should be used where appropriate to describe API endpoints and their request and response contracts.

Relevant Springdoc OpenAPI annotations may include:

- "@Tag": Groups related API endpoints.
- "@Operation": Describes an API operation.
- "@Parameter": Documents request parameters.
- "@ApiResponse": Documents possible API responses.
- "@RequestBody": Describes request body documentation.
- "@Schema": Describes request and response models.
- "@ExampleObject": Provides request or response examples.
- "@SecurityRequirement": Specifies applicable security requirements.

Annotations must be used consistently and should provide meaningful information.

Avoid unnecessary or duplicated documentation.

OpenAPI documentation must accurately reflect the actual endpoint behavior.

10. Documentation Consistency

All ShopFlow backend modules must follow the same API documentation conventions.

Examples of modules include:

- Authentication.
- Products and Categories.
- Inventory and Warehouses.
- Sales and POS.
- Customers and Payments.
- Suppliers and Purchasing.
- Returns.
- Reports.

Each module must maintain consistent documentation for:

- Endpoint naming.
- HTTP methods.
- Request parameters.
- Request body structures.
- Response structures.
- HTTP status codes.
- Error responses.
- Authentication requirements.
- Examples.

When an API contract changes, its documentation must be updated accordingly.

Documentation must not describe outdated or unimplemented behavior.

11. Documentation Maintenance

API documentation is part of the API implementation and must be maintained throughout development.

Developers must:

1. Document new endpoints when they are implemented.
2. Update documentation when request or response structures change.
3. Update possible error responses when endpoint behavior changes.
4. Document authentication and authorization requirements when applicable.
5. Verify that OpenAPI documentation reflects the current implementation.
6. Review Swagger UI to ensure that the documented endpoints are accessible and understandable.

12. Scope

This document defines the standards for documenting ShopFlow REST APIs.

It establishes consistent documentation conventions for current and future backend modules.

It does not implement business endpoints or business logic.

OpenAPI and Swagger UI are already configured as part of the backend foundation.

Future API implementations must follow these standards.

---

Related Documents:

- "API_STANDARDS.md"
- "API_ERROR_HANDLING.md"
- "API_VALIDATION_STANDARDS.md"
- "BACKEND_ARCHITECTURE.md"