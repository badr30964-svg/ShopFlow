package com.example.shopflow.shared.response;

import java.time.Instant;


public record ApiResponse<T>(
        boolean success,
        String message,
        T data,
        Instant timestamp,
        String path
) {}