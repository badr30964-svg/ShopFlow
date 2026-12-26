ShopFlow REST API Standards

1. Overview

ShopFlow backend follows RESTful API design principles to provide consistent, predictable, and maintainable communication between the backend and client applications.

All API endpoints must follow the standards defined in this document.

2. API Versioning

All API endpoints must include a version prefix.

The initial API version is:

"/api/v1/"

Examples:

- "/api/v1/products"
- "/api/v1/categories"
- "/api/v1/sales"
- "/api/v1/customers"

A new API version should be introduced when making breaking changes that cannot remain compatible with the existing version.

3. Endpoint Naming Conventions

- Use plural nouns for resource names.
- Use lowercase letters.
- Use kebab-case for compound resource names.
- Use resource IDs to identify individual resources.
- Avoid action verbs in endpoint paths.
- Use nested resources when representing clear parent-child relationships.

Examples:

Operation| Endpoint
List products| "GET /api/v1/products"
Get product| "GET /api/v1/products/{id}"
Create product| "POST /api/v1/products"
Update product| "PUT /api/v1/products/{id}"
Delete product| "DELETE /api/v1/products/{id}"
Get supplier purchases| "GET /api/v1/suppliers/{id}/purchases"

4. HTTP Methods

Method| Purpose
GET| Retrieve resources
POST| Create a resource or perform a non-idempotent operation
PUT| Replace a resource representation
PATCH| Partially update a resource
DELETE| Delete a resource

GET requests must not modify application state.

5. HTTP Status Codes

The following status codes should be used consistently:

Status Code| Meaning| Typical Usage
200 OK| Successful request| Retrieve or update a resource
201 Created| Resource created| Successful resource creation
204 No Content| Successful request without response body| Successful deletion
400 Bad Request| Invalid request| Validation errors or malformed input
401 Unauthorized| Authentication required or failed| Missing or invalid authentication
403 Forbidden| Access denied| Authenticated user lacks permission
404 Not Found| Resource not found| Requested resource does not exist
409 Conflict| Resource conflict| Duplicate or conflicting data
500 Internal Server Error| Unexpected server error| Unhandled server-side errors

A response with status code 204 must not contain a response body.

6. Standard Response Format

6.1 Success Response

All successful responses containing a response body must use the shared "ApiResponse<T>" structure.

Fields:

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

6.2 Error Response

All API errors must follow the shared "ApiErrorResponse" structure.

Error responses must provide consistent information without exposing stack traces, internal exception details, or sensitive system information.

Validation errors must use the standard field-error structure.

Refer to "API_VALIDATION_STANDARDS.md" for validation-specific details.

7. Pagination and Filtering

Endpoints that return potentially large collections should support pagination.

Standard query parameters:

Parameter| Purpose| Default
"page"| Zero-based page index| 0
"size"| Number of records per page| 20

Example:

"GET /api/v1/products?page=0&size=20"

Filtering and searching should use descriptive query parameters.

Example:

"GET /api/v1/products?page=0&size=20&categoryId=3&search=laptop"

Guidelines:

- Page numbering starts at zero.
- The default page size is 20.
- The maximum allowed page size is 100 records.
- Endpoints should enforce a reasonable maximum page size.
- Filtering parameters should be named consistently.
- Pagination metadata should be included in the response data when pagination is implemented.

8. API Design Principles

- Keep endpoint naming consistent across all features.
- Use appropriate HTTP methods and status codes.
- Maintain a consistent response structure.
- Validate incoming requests.
- Avoid exposing internal implementation details.
- Keep API contracts predictable for client applications.
- Apply these standards to future modules.

9. Scope

This document defines REST API conventions for ShopFlow.

It establishes standards for future endpoints but does not implement product, inventory, sales, purchasing, or other business APIs.
## CORS Policy

### Allowed Origins

The backend allows requests from the following development origins:

- http://localhost:5173
- http://127.0.0.1:5173

Production origins must be explicitly configured before deployment.

### Allowed HTTP Methods

- GET
- POST
- PUT
- PATCH
- DELETE
- OPTIONS

### Allowed Headers

- Authorization
- Content-Type

### Credentials

Cross-origin credentials are disabled by default.

### Scope

CORS configuration applies to API endpoints under `/api/**`.

Only explicitly approved frontend origins are allowed.

CORS settings must be reviewed and updated when frontend environments change.