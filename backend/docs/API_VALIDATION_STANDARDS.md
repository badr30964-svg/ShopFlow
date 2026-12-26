ShopFlow – API Validation Standards

1. Purpose

This document defines the request validation standards used in the ShopFlow Backend.

The goal is to ensure that incoming API requests are validated consistently and that validation errors are returned in a predictable format.

These standards apply to the Spring Boot REST API.

2. Validation Technologies

ShopFlow uses:

- Jakarta Bean Validation.
- Spring Boot Validation integration.
- "@Valid" for validating request body objects.
- "@Validated" for method-level validation.

3. Request Body Validation

Request body objects must be validated using "@Valid".

Example:

@PostMapping("/products")
public ResponseEntity<?> createProduct(
        @Valid @RequestBody CreateProductRequest request
) {
    // Business logic
}

Validation constraints should be declared on DTO fields or record components.

Example:

public record CreateProductRequest(

        @NotBlank(message = "Product name is required")
        @Size(max = 100, message = "Product name must not exceed 100 characters")
        String name,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.0", inclusive = false,
                message = "Price must be greater than 0")
        BigDecimal price

) {}

The constraints used must match the requirements of each field.

4. Method Parameter Validation

Method-level validation uses "@Validated" on the controller or relevant Spring component.

Example:

@RestController
@Validated
public class ProductController {

    @GetMapping
    public String getProducts(
            @RequestParam
            @Min(value = 1, message = "Page must be at least 1")
            @Max(value = 100, message = "Page must not exceed 100")
            int page
    ) {
        return "valid page";
    }
}

5. Common Validation Constraints

The following Jakarta Validation constraints are available for use according to field requirements:

Constraint| Purpose
"@NotNull"| Rejects null values
"@NotBlank"| Rejects null, empty, or whitespace-only strings
"@NotEmpty"| Rejects null or empty strings and collections
"@Size"| Defines minimum and maximum size
"@Email"| Validates email format
"@Min"| Defines minimum numeric value
"@Max"| Defines maximum numeric value
"@DecimalMin"| Defines minimum decimal value
"@DecimalMax"| Defines maximum decimal value
"@Positive"| Requires a positive number
"@PositiveOrZero"| Requires zero or a positive number

Only applicable constraints should be used for each field.

6. Validation Error Handling

Validation exceptions are handled centrally by "GlobalExceptionHandler".

The following exceptions are handled:

Exception| Description| HTTP Status
"MethodArgumentNotValidException"| Invalid request body fields| 400
"ConstraintViolationException"| Method or parameter constraint violations| 400
"MissingServletRequestParameterException"| Required request parameter is missing| 400
"MethodArgumentTypeMismatchException"| Invalid request parameter type| 400
"HttpMessageNotReadableException"| Invalid or unreadable request body| 400

7. Standard Validation Error Response

All validation errors use the "ApiErrorResponse" structure.

Example:

{
  "success": false,
  "message": "Validation failed",
  "status": 400,
  "errors": [
    {
      "field": "name",
      "message": "Name is required"
    },
    {
      "field": "email",
      "message": "Email must be valid"
    }
  ],
  "timestamp": "2026-12-03T10:00:00Z",
  "path": "/api/products"
}

Response Fields

Field| Description
"success"| Always false for error responses
"message"| General error description
"status"| HTTP status code
"errors"| List of field validation errors
"timestamp"| Time when the error occurred
"path"| Request URI

Each field error contains:

- "field": Name of the invalid field or parameter.
- "message": Validation error message.

8. Multiple Validation Errors

The API returns all detected field validation errors in the same response.

Clients must not assume that only one validation error will be returned.

The order of errors is not guaranteed.

9. Invalid Request Bodies and Parameters

For invalid JSON or unreadable request bodies:

- HTTP status: "400 Bad Request".
- Message: "Invalid request body".
- Errors: Empty list.

For missing required request parameters:

- HTTP status: "400 Bad Request".
- Message: "Required request parameter is missing".
- Errors: Empty list.

For invalid request parameter types:

- HTTP status: "400 Bad Request".
- Message: "Invalid request parameter type".
- Errors: Empty list.

10. Validation Response Rules

The following rules apply:

1. Error responses must use "ApiErrorResponse".
2. Validation failures must return HTTP 400.
3. Field validation errors must use "ApiFieldError".
4. Validation messages should be clear and understandable.
5. Multiple validation errors must be returned together.
6. Internal exception details must not be exposed in API error messages.
7. The response must include a timestamp and request path.

11. Testing Standards

Validation behavior must be covered by automated tests.

The current integration tests cover:

- Valid request acceptance.
- Blank name rejection.
- Blank email rejection.
- Invalid email rejection.
- Maximum name length validation.
- Minimum page value validation.
- Maximum page value validation.
- Missing request parameter.
- Invalid request parameter type.
- Invalid JSON.
- Multiple validation errors.

The exception handler tests verify:

- HTTP status codes.
- Standard error response structure.
- Validation field names and messages.
- Timestamp and request path.
- Handling of multiple field errors.

Run the validation integration tests:

./mvnw -Dtest=ApiValidationIntegrationTest test

Run the exception handler tests:

./mvnw -Dtest=GlobalExceptionHandlerTest test

Run the complete backend test suite:

./mvnw test

On Windows, use "mvnw.cmd" instead of "./mvnw".

12. Important Notes

- Validation constraints must reflect actual business requirements.
- Validation belongs at the API boundary; business rules must also be enforced in the appropriate service or domain layer when necessary.
- DTO validation examples in the current integration tests are test fixtures, not production business DTOs.
- New API endpoints must follow these standards.
- This document describes the current validation implementation and its testing conventions. It does not mean that every listed constraint is already used in production DTOs.