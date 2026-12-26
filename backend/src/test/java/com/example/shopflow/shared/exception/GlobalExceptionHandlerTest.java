package com.example.shopflow.shared.exception;

import com.example.shopflow.shared.response.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Set;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class GlobalExceptionHandlerTest {
    private GlobalExceptionHandler handler;
    private HttpServletRequest request;
    @BeforeEach
    void setUp(){
        handler = new GlobalExceptionHandler();

        request = mock(HttpServletRequest.class);

        when(request.getRequestURI()).thenReturn("/api/products/15");
    }
    @Test
    void shouldHandleResourceNotFoundException(){
        ResourceNotFoundException exception= new ResourceNotFoundException
                ("Product not found");
        ResponseEntity<ApiErrorResponse> response = handler
                .handleResourceNotFound(exception,request);
        assertEquals(HttpStatus.NOT_FOUND,
                response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(404,response.getBody().status());
        assertNotNull(response.getBody().timestamp());
        assertFalse(
                response.getBody().success()
        );
        assertEquals("Product not found",
                response.getBody().message());
        assertEquals("/api/products/15",
                response.getBody().path());
    }
    @Test
    void shouldHandleResourceConflictException(){
        ResourceConflictException exception= new ResourceConflictException
                ("Product already exist");
        ResponseEntity<ApiErrorResponse> response = handler
                .handleResourceConflict(exception,request);
        assertEquals(
                HttpStatus.CONFLICT,
                response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(409,response.getBody().status());
        assertNotNull(response.getBody().timestamp());
        assertFalse(

                response.getBody().success()
        );
        assertEquals("Product already exist",
                response.getBody().message());
        assertEquals("/api/products/15",
                response.getBody().path());
    }
    @Test
    void shouldHandleBusinessException(){
        BusinessException exception= new BusinessException
                ("Invalid business operation");
        ResponseEntity<ApiErrorResponse> response = handler
                .handleBusinessException(exception,request);
        assertEquals(
                HttpStatus.BAD_REQUEST,
                response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400,response.getBody().status());
        assertNotNull(response.getBody().timestamp());
        assertFalse(
                response.getBody().success()
        );
        assertEquals("Invalid business operation",
                response.getBody().message());
        assertEquals("/api/products/15"
                ,response.getBody().path());
    }
    @Test
    void shouldHandleUnexpectedException(){
        Exception exception= new RuntimeException
                ("Database connection details");
        ResponseEntity<ApiErrorResponse> response = handler
                .handleUnexpectedException(exception,request);
        assertEquals(
                HttpStatus.INTERNAL_SERVER_ERROR,
                response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(500,response.getBody().status());
        assertNotNull(response.getBody().timestamp());
        assertNotEquals("Database connection details",response.getBody().message());
        assertFalse(
                response.getBody().success()
        );
        assertEquals("An unexpected error occurred"
                ,response.getBody().message());
        assertFalse(response.getBody().toString().contains("Database connection details"));
        assertEquals("/api/products/15"
                ,response.getBody().path());
    }
    @Test
    void shouldHandleConstraintViolationException(){
        @SuppressWarnings("unchecked")
        ConstraintViolation<Object> violation = mock(ConstraintViolation.class);

        Path path = mock(Path.class);

        when(path.toString()).thenReturn("validatePage.page");
        when(violation.getPropertyPath()).thenReturn(path);
        when(violation.getMessage()).thenReturn("must be greater than 0");
        Set<ConstraintViolation<?>> violations = Set.of(violation);
        ConstraintViolationException exception =
                new ConstraintViolationException(violations);

        ResponseEntity<ApiErrorResponse> response = handler
                .handleConstraintViolation(exception,request);
        assertEquals(
                HttpStatus.BAD_REQUEST,
                response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().success());
        assertEquals(
                "Validation failed",
                response.getBody().message()
        );
        assertEquals(400,
                response.getBody().status());
        assertNotNull(response.getBody().timestamp());
        assertEquals(1, response.getBody().errors().size());

        assertEquals(
                "page",
                response.getBody().errors().get(0).field()
        );

        assertEquals(
                "must be greater than 0",
                response.getBody().errors().get(0).message()
        );
        assertEquals("/api/products/15",
                response.getBody().path());
    }
    @Test
    void shouldHandleMethodArgumentNotValidException() {
        Object target = new Object();

        BindingResult bindingResult =
                new BeanPropertyBindingResult(target, "request");

        bindingResult.addError(
                new FieldError(
                        "request",
                        "name",
                        "",
                        false,
                        null,
                        null,
                        "Name is required"
                )
        );

        bindingResult.addError(
                new FieldError(
                        "request",
                        "price",
                        "",
                        false,
                        null,
                        null,
                        "Price must be greater than 0"
                )
        );

        MethodArgumentNotValidException exception =
                new MethodArgumentNotValidException(
                        null,
                        bindingResult
                );

        ResponseEntity<ApiErrorResponse> response = handler
                .handleValidationException(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400,response.getBody().status());
        assertNotNull(response.getBody().timestamp());
        assertFalse(response.getBody().success());
        assertEquals("Validation failed", response.getBody().message());
        assertEquals(2, response.getBody().errors().size());
        assertEquals("name", response.getBody().errors().get(0).field());
        assertEquals("Name is required", response.getBody().errors().get(0).message());
        assertEquals("/api/products/15", response.getBody().path());
        assertEquals(
                "price",
                response.getBody().errors().get(1).field()
        );

        assertEquals(
                "Price must be greater than 0",
                response.getBody().errors().get(1).message()
        );
    }

    @Test
    void shouldHandleMissingRequestParameter(){
        MissingServletRequestParameterException exception=
                new MissingServletRequestParameterException
                ("page", "int");
        ResponseEntity<ApiErrorResponse> response = handler
                .handleMissingRequestParameter(exception,request);
        assertEquals(
                HttpStatus.BAD_REQUEST,
                response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400,response.getBody().status());
        assertNotNull(response.getBody().timestamp());
        assertFalse(response.getBody().success());

        assertEquals("Required request parameter is missing",
                response.getBody().message());
        assertTrue(response.getBody().errors().isEmpty());
        assertEquals("/api/products/15",
                response.getBody().path());
    }

    @Test
    void shouldHandleTypeMismatch(){
        MethodArgumentTypeMismatchException exception=
                new MethodArgumentTypeMismatchException
                ("abc", Integer.class,"page",null,
                        new IllegalArgumentException("Invalid integer"));
        ResponseEntity<ApiErrorResponse> response = handler
                .handleTypeMismatch(exception,request);
        assertEquals(
                HttpStatus.BAD_REQUEST,
                response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().success());
        assertEquals(400,
                response.getBody().status());
        assertNotNull(response.getBody().timestamp());
        assertEquals(
                "Invalid request parameter type",
                response.getBody().message()
        );
        assertTrue(response.getBody().errors().isEmpty());
        assertEquals("/api/products/15",
                response.getBody().path());
    }

    @Test
    void shouldHandleInvalidRequestBody() {
        HttpMessageNotReadableException exception =
                new HttpMessageNotReadableException(
                        "Invalid JSON",
                        null
                );

        ResponseEntity<ApiErrorResponse> response = handler
                .handleInvalidRequestBody(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().timestamp());
        assertFalse(response.getBody().success());
        assertEquals(400, response.getBody().status());
        assertEquals(
                "Invalid request body",
                response.getBody().message()
        );
        assertNotEquals("Invalid JSON",response.getBody().message());
        assertTrue(response.getBody().errors().isEmpty());
        assertEquals("/api/products/15", response.getBody().path());
    }

}