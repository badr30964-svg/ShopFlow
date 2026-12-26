API Error Handling

1. Purpose

This document defines the standard error-handling strategy for the ShopFlow backend.

The goal is to provide consistent, predictable, and secure error responses across all API endpoints.

2. General Principles

- All API errors must follow the standard "ApiErrorResponse" structure.
- HTTP status codes must accurately represent the error.
- Internal technical exception details must never be exposed to API clients.
- Business Exception messages must contain safe, user-facing descriptions.
- Validation errors should provide useful field-level information.
- Unexpected exceptions must be logged internally.
- Error responses must include a timestamp and request path.

3. Standard Error Response

All API errors use the "ApiErrorResponse" structure:

{
"success": false,
"message": "Validation failed",
"status": 400,
"errors": [
{
"field": "name",
"message": "Name is required"
}
],
"timestamp": "2026-12-04T12:00:00Z",
"path": "/api/v1/products"
}

Response Fields

Field| Description
success| Always false for error responses
message| General error description
status| HTTP status code
errors| List of field-level errors; empty when not applicable
timestamp| Time when the error occurred
path| Request URI that caused the error

4. HTTP Status Code Mapping

Status Code| Meaning| Usage
400| Bad Request| Invalid input, validation errors, or malformed request
401| Unauthorized| Authentication is required
403| Forbidden| Access is not permitted
404| Not Found| Requested resource does not exist
409| Conflict| Resource conflict or duplicate data
500| Internal Server Error| Unexpected server-side errors

Authentication-related responses (401 and 403) will be handled as part of the future authentication and security implementation.

5. Exception Handling Strategy

ShopFlow uses a centralized exception-handling mechanism through "GlobalExceptionHandler", annotated with "@RestControllerAdvice".

The handler is responsible for converting exceptions into consistent API error responses.

Supported Exceptions

Exception| HTTP Status| Description
ResourceNotFoundException| 404| Requested resource was not found
ResourceConflictException| 409| Resource conflict
BusinessException| 400| Business operation cannot be completed
MethodArgumentNotValidException| 400| Request body validation failed
ConstraintViolationException| 400| Method parameter or constraint validation failed
MissingServletRequestParameterException| 400| Required request parameter is missing
MethodArgumentTypeMismatchException| 400| Request parameter has an invalid type
HttpMessageNotReadableException| 400| Request body is malformed or unreadable
Exception| 500| Unexpected application error

6. Validation Error Handling

Validation errors return:

- HTTP status "400 Bad Request".
- General message: "Validation failed".
- A list of field errors containing the field name and validation message.

Multiple validation errors can be returned in a single response.

7. Unexpected Exception Handling

Unexpected exceptions are handled centrally.

The backend must:

- Return HTTP status "500 Internal Server Error".
- Return a generic message: "An unexpected error occurred".
- Log the original exception internally using SLF4J, including its stack trace.
- Never expose internal exception messages, database details, or stack traces to API clients.

8. Security Considerations

- Error responses must not expose sensitive internal information.
- Business exception messages must contain safe, user-facing descriptions.
- Internal technical details should remain in server logs.
- Stack traces must not be returned in API responses.

9. Implementation

The error-handling implementation is located in:

shared/
└── exception/
├── BusinessException.java
├── ResourceNotFoundException.java
├── ResourceConflictException.java
└── GlobalExceptionHandler.java

shared/
└── response/
├── ApiErrorResponse.java
└── ApiFieldError.java

10. Testing Requirements

The error-handling implementation must be tested to verify:

- Correct HTTP status codes.
- Consistent error response structure.
- Correct request path and timestamp.
- Proper handling of multiple validation errors.
- Correct handling of malformed request bodies.
- Protection against exposing internal exception details.
- unexpected exceptions must be logged internally with their stack traces.