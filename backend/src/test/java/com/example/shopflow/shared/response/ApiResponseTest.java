package com.example.shopflow.shared.response;


import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
class ApiResponseTest {



    @Test
    void shouldCreateSuccessfulApiResponse(){
        Instant timestamp = Instant.now();
        ApiResponse<List<String>> response = new ApiResponse<>(
                true,
                "products retrieved successfully",
                List.of("Laptop","Phone"),
                timestamp,
                "/api/v1/products"
        );
        assertTrue(response.success());
        assertEquals("products retrieved successfully",response.message());
        assertEquals(2,response.data().size());
        assertEquals(timestamp,response.timestamp());
        assertEquals("/api/v1/products",response.path());
    }

    @Test
    void shouldSerializeApiResponseToJson() throws Exception{
        ObjectMapper objectMapper=new ObjectMapper();


    Instant timestamp= Instant.now();

    ApiResponse<List<String>> response= new ApiResponse<>(
            true,
            "products retrieved successfully",
            List.of("Laptop","Phone"),
            timestamp,
            "/api/v1/products"

    );
    String json = objectMapper.writeValueAsString(response);
    assertTrue(json.contains("\"success\":true"));
    assertTrue(json.contains("\"message\":\"products retrieved successfully\""));
    assertTrue(json.contains("\"data\":[\"Laptop\",\"Phone\"]"));
    assertTrue(json.contains("\"path\":\"/api/v1/products\""));
    assertTrue(json.contains("\"timestamp\""));
}}