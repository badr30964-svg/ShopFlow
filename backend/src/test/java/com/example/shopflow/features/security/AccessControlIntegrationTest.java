package com.example.shopflow.features.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AccessControlIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldRejectAnonymousAccessToEveryProtectedEndpoint() throws Exception {
        String[] protectedGets = {
                "/api/v1/users",
                "/api/v1/categories",
                "/api/v1/products",
                "/api/v1/warehouses",
                "/api/v1/inventory/balances",
                "/api/v1/inventory/low-stock?warehouseId=1",
                "/api/v1/customers",
                "/api/v1/sales",
                "/api/v1/suppliers",
                "/api/v1/purchases",
                "/api/v1/returns",
                "/api/v1/reports/sales-summary",
                "/api/v1/settings",
                "/api/v1/audit-logs"
        };

        for (String path : protectedGets) {
            mockMvc.perform(get(path))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Test
    void shouldRejectAnonymousWrites() throws Exception {
        String[] protectedPosts = {
                "/api/v1/products",
                "/api/v1/sales",
                "/api/v1/customers",
                "/api/v1/purchases",
                "/api/v1/inventory/movements",
                "/api/v1/sales/sync"
        };

        for (String path : protectedPosts) {
            mockMvc.perform(post(path)
                            .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isUnauthorized());
        }
    }
}
