package com.example.shopflow.shared.response;

import java.time.Instant;
import java.util.List;

public record ApiErrorResponse(
        boolean success,
        String message,
        int status,
        List<ApiFieldError> errors,
        Instant timestamp,
        String path
) {
    public ApiErrorResponse {
        if (success){
            throw new IllegalArgumentException("response cannot be successful");
        }
        errors = errors == null ? List.of() : List.copyOf(errors);
    }

}