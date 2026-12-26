package com.example.shopflow.shared.response;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ApiErrorResponseTest {
    @Test
    void shouldCreateApiErrorResponse(){
        Instant timestamp= Instant.now();
        List<ApiFieldError> errors=List.of(new ApiFieldError("email","must be valid"));

        ApiErrorResponse response = new ApiErrorResponse(
                false,
                "Validation failed",
                400,
                errors,
                timestamp,
                "/api/v1/users"
        );
        assertFalse(response.success());
        assertEquals("Validation failed",response.message());
        assertEquals(400,response.status());
        assertEquals(errors,response.errors());
        assertEquals(timestamp,response.timestamp());
        assertEquals("/api/v1/users",response.path());
    }
    @Test
    void shouldRejectSuccessfulErrorResponse(){
        assertThrows(IllegalArgumentException.class,()->{
            new ApiErrorResponse(
                    true,
                    "Success",
                    200,
                    List.of(),
                    Instant.now(),
                    "/api/v1/users"
            );
        });
    }
    @Test
    void shouldUseEmptyListWhenErrorsAreNull(){
        ApiErrorResponse response = new ApiErrorResponse(
                false,
                "Validation failed",
                400,
                null,
                Instant.now(),
                "/api/v1/users"
        );
        assertNotNull(response.errors());
        assertTrue(response.errors().isEmpty());
    }
    @Test
    void shouldReturnImmutableErrorsList(){
        ApiErrorResponse response= new ApiErrorResponse(
                false,
                "Validation failed",
                400,
                List.of(new ApiFieldError("email","must be valid")),
                Instant.now(),
                "/api/v1/users"
        );
        assertThrows(UnsupportedOperationException.class,()->{
            response.errors().add(new ApiFieldError("password","is required"));
        });
    }

    @Test
    void shouldSerializeApiErrorResponseToJson() throws Exception {
        ObjectMapper objectMapper = new ObjectMapper();

        Instant timestamp = Instant.now();

        List<ApiFieldError> errors = List.of(
                new ApiFieldError("email", "must be valid")
        );

        ApiErrorResponse response = new ApiErrorResponse(
                false,
                "Validation failed",
                400,
                errors,
                timestamp,
                "/api/v1/users"
        );

        String json = objectMapper.writeValueAsString(response);

        assertTrue(json.contains("\"success\":false"));
        assertTrue(json.contains("\"message\":\"Validation failed\""));
        assertTrue(json.contains("\"status\":400"));
        assertTrue(json.contains("\"field\":\"email\""));
        assertTrue(json.contains("\"path\":\"/api/v1/users\""));
    }
}
