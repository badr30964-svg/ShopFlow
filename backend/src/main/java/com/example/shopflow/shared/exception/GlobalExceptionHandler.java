package com.example.shopflow.shared.exception;

import com.example.shopflow.features.authentication.application.InvalidRefreshTokenException;
import com.example.shopflow.shared.response.ApiErrorResponse;
import com.example.shopflow.shared.response.ApiFieldError;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;


@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse>
    handleResourceNotFound(ResourceNotFoundException exception,
                           HttpServletRequest request){
        ApiErrorResponse response= new ApiErrorResponse(
                false,
                exception.getMessage(),
                HttpStatus.NOT_FOUND.value(),
                List.of(),
                Instant.now(),
                request.getRequestURI()
        );
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(response);
    }
    @ExceptionHandler(ResourceConflictException.class)
    public ResponseEntity<ApiErrorResponse>
    handleResourceConflict(ResourceConflictException exception
            ,HttpServletRequest request){
        ApiErrorResponse response= new ApiErrorResponse(
                false,
                exception.getMessage(),
                HttpStatus.CONFLICT.value(),
                List.of(),
                Instant.now(),
                request.getRequestURI()
        );
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(response);
    }
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiErrorResponse>
    handleBusinessException(BusinessException exception,
                            HttpServletRequest request){
        ApiErrorResponse response= new ApiErrorResponse(
                false,
                exception.getMessage(),
                HttpStatus.BAD_REQUEST.value(),
                List.of(),
                Instant.now(),
                request.getRequestURI()
        );
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse>
    handleValidationException
            (MethodArgumentNotValidException exception,
             HttpServletRequest request){
        List<ApiFieldError> errors= exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> new ApiFieldError(
                        error.getField(),
                        error.getDefaultMessage()
                )).toList();
        ApiErrorResponse response= new ApiErrorResponse(
                false,
                "Validation failed",
                HttpStatus.BAD_REQUEST.value(),
                errors,
                Instant.now(),request.getRequestURI()
        );
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiErrorResponse>
    handleMissingRequestParameter
            (MissingServletRequestParameterException exception,
             HttpServletRequest request){
        ApiErrorResponse response= new ApiErrorResponse(
                false,
                "Required request parameter is missing",
                HttpStatus.BAD_REQUEST.value(),
                List.of(),
                Instant.now(),
                request.getRequestURI()
        );
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorResponse>
    handleTypeMismatch(MethodArgumentTypeMismatchException exception,
                       HttpServletRequest request){
        ApiErrorResponse response= new ApiErrorResponse(
                false,
                "Invalid request parameter type",
                HttpStatus.BAD_REQUEST.value(),
                List.of(),
                Instant.now(),
                request.getRequestURI()
        );
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorResponse>
    handleConstraintViolation(ConstraintViolationException exception,
                       HttpServletRequest request){
        List<ApiFieldError> errors = exception.getConstraintViolations()
                .stream()
                .map(violation -> {
                    String propertyPath = violation.getPropertyPath().toString();

                    int lastDot = propertyPath.lastIndexOf('.');

                    String fieldName = lastDot >= 0
                            ? propertyPath.substring(lastDot + 1)
                            : propertyPath;

                    return new ApiFieldError(
                            fieldName,
                            violation.getMessage()
                    );
                })
                .toList();
        ApiErrorResponse response= new ApiErrorResponse(
                false,
                "Validation failed",
                HttpStatus.BAD_REQUEST.value(),
                errors,
                Instant.now(),
                request.getRequestURI()
        );
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiErrorResponse> handleBadCredentials
            (
                    BadCredentialsException exception,
                    HttpServletRequest request
            ){
        ApiErrorResponse response= new ApiErrorResponse(
              false,
              "Invalid email or password",
              HttpStatus.UNAUTHORIZED.value(),
              List.of(),
              Instant.now(),
              request.getRequestURI()
        );
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(response);

    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse>
    handleUnexpectedException(Exception exception,HttpServletRequest request){
        logger.error(
                "Unexpected error occurred while processing request: {}",
                request.getRequestURI(),
                exception
        );
        ApiErrorResponse response= new ApiErrorResponse(
                false,
                "An unexpected error occurred",
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                List.of(),
                Instant.now(),
                request.getRequestURI()
        );
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
    }
    @ExceptionHandler
            (HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse>
    handleInvalidRequestBody
            (HttpMessageNotReadableException exception,
             HttpServletRequest request){
        ApiErrorResponse response= new ApiErrorResponse(
                false,
                "Invalid request body",
                HttpStatus.BAD_REQUEST.value(),
                List.of(),
                Instant.now(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(response);

    }

    @ExceptionHandler(UnauthorizedAccessException.class)
    public ResponseEntity<ApiErrorResponse> handleUnauthorizedAccess
            (UnauthorizedAccessException exception,
             HttpServletRequest request){
        ApiErrorResponse response= new ApiErrorResponse(
                false,
                exception.getMessage(),
                HttpStatus.UNAUTHORIZED.value(),
                List.of(),
                Instant.now(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(response);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNoResourceFound
            (NoResourceFoundException exception,
             HttpServletRequest request){
        ApiErrorResponse response= new ApiErrorResponse(
                false,
                "Resource not found",
                HttpStatus.NOT_FOUND.value(),
                List.of(),
                Instant.now(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(ForbiddenOperationException.class)
    public ResponseEntity<ApiErrorResponse> handleForbiddenOperation
            (ForbiddenOperationException exception,
             HttpServletRequest request){
        ApiErrorResponse response= new ApiErrorResponse(
                false,
                exception.getMessage(),
                HttpStatus.FORBIDDEN.value(),
                List.of(),
                Instant.now(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(response);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleAccessDenied
            (AccessDeniedException exception,
             HttpServletRequest request){
        ApiErrorResponse response= new ApiErrorResponse(
                false,
                "Access denied",
                HttpStatus.FORBIDDEN.value(),
                List.of(),
                Instant.now(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(response);
    }

    @ExceptionHandler(InvalidRefreshTokenException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidRefreshTokenException
            (
                    InvalidRefreshTokenException exception,
                    HttpServletRequest request
                    ){
        ApiErrorResponse response= new ApiErrorResponse(
                false,
                exception.getMessage(),
                HttpStatus.UNAUTHORIZED.value(),
                List.of(),
                Instant.now(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(response);
    }

}