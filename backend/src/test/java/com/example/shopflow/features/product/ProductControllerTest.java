package com.example.shopflow.features.product;

import com.example.shopflow.features.product.application.ProductService;
import com.example.shopflow.features.product.presentation.ProductController;
import com.example.shopflow.features.product.presentation.dto.ProductRequest;
import com.example.shopflow.features.product.presentation.dto.ProductResponse;
import com.example.shopflow.shared.response.PageResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    void shouldReturnPagedProducts() throws Exception {
        ProductResponse product = new ProductResponse(
                1L,
                "SKU-001",
                "Laptop",
                null,
                null,
                new BigDecimal("1500.00"),
                new BigDecimal("1200.00"),
                new BigDecimal("2.00"),
                true,
                Instant.now(),
                Instant.now()
        );
        when(productService.getProducts(
                any(),
                any(),
                any(),
                anyInt(),
                anyInt(),
                anyString(),
                anyString()
        )).thenReturn(new PageResponse<>(List.of(product), 0, 20, 1, 1, true));

        mockMvc.perform(get("/api/v1/products").param("search", "lap"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].sku").value("SKU-001"));
    }

    @Test
    void shouldCreateProduct() throws Exception {
        ProductResponse product = new ProductResponse(
                2L,
                "SKU-002",
                "Mouse",
                null,
                null,
                new BigDecimal("25.00"),
                new BigDecimal("15.00"),
                new BigDecimal("5.00"),
                true,
                Instant.now(),
                Instant.now()
        );
        when(productService.createProduct(any(ProductRequest.class))).thenReturn(product);

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "sku": "SKU-002",
                                    "name": "Mouse",
                                    "sellingPrice": 25.00,
                                    "costPrice": 15.00,
                                    "minStockLevel": 5.00
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Mouse"));
    }

    @Test
    void shouldRejectNegativePrice() throws Exception {
        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "sku": "SKU-003",
                                    "name": "Keyboard",
                                    "sellingPrice": -1.00,
                                    "costPrice": 15.00,
                                    "minStockLevel": 5.00
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void shouldRejectMissingSku() throws Exception {
        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "sku": "",
                                    "name": "Keyboard",
                                    "sellingPrice": 10.00,
                                    "costPrice": 5.00,
                                    "minStockLevel": 1.00
                                }
                                """))
                .andExpect(status().isBadRequest());
    }
}
