package com.example.shopflow.features.inventory;

import com.example.shopflow.features.user.domain.AppUser;
import com.example.shopflow.features.user.domain.Role;
import com.example.shopflow.features.user.infrastructure.AppUserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class InventoryIntegrationTest {

    private static final String PASSWORD = "Password123";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final List<Long> userIds = new ArrayList<>();

    private AppUser manager;
    private AppUser cashier;
    private Long categoryId;
    private Long productId;
    private Long mainWarehouseId;
    private Long secondWarehouseId;

    @BeforeEach
    void setUp() throws Exception {
        manager = createUser("Inventory Manager", "inv-manager@shopflow.test", Role.MANAGER);
        cashier = createUser("Inventory Cashier", "inv-cashier@shopflow.test", Role.CASHIER);
        categoryId = createCategory();
        productId = createProduct();
        mainWarehouseId = createWarehouse("Main Store");
        secondWarehouseId = createWarehouse("Back Store");
    }

    @AfterEach
    void tearDown() {
        jdbcTemplate.update("delete from inventory_movements where product_id = ?", productId);
        jdbcTemplate.update("delete from inventory_balances where product_id = ?", productId);
        jdbcTemplate.update("delete from products where id = ?", productId);
        jdbcTemplate.update("delete from categories where id = ?", categoryId);
        jdbcTemplate.update("delete from warehouses where id in (?, ?)",
                mainWarehouseId, secondWarehouseId);
        userIds.forEach(appUserRepository::deleteById);
        userIds.clear();
    }

    @Test
    void shouldIncreaseAndDecreaseStock() throws Exception {
        stockIn(mainWarehouseId, "10.000");
        assertEquals(0, new BigDecimal("10.000").compareTo(
                currentBalance(mainWarehouseId)));

        stockOut(mainWarehouseId, "4.000");
        assertEquals(0, new BigDecimal("6.000").compareTo(
                currentBalance(mainWarehouseId)));

        mockMvc.perform(get("/api/v1/inventory/movements")
                        .param("productId", String.valueOf(productId))
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(2));
    }

    @Test
    void shouldRejectStockOutBeyondAvailableQuantity() throws Exception {
        stockIn(mainWarehouseId, "2.000");

        mockMvc.perform(post("/api/v1/inventory/movements")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "productId": %d,
                                    "warehouseId": %d,
                                    "type": "OUT",
                                    "quantity": 5.000,
                                    "reason": "too much"
                                }
                                """.formatted(productId, mainWarehouseId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Insufficient stock in the selected warehouse"));
    }

    @Test
    void shouldMoveStockBetweenWarehouses() throws Exception {
        stockIn(mainWarehouseId, "10.000");

        mockMvc.perform(post("/api/v1/inventory/transfers")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "productId": %d,
                                    "fromWarehouseId": %d,
                                    "toWarehouseId": %d,
                                    "quantity": 3.000,
                                    "reason": "restock"
                                }
                                """.formatted(productId, mainWarehouseId, secondWarehouseId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.length()").value(2));

        assertEquals(0, new BigDecimal("7.000").compareTo(
                currentBalance(mainWarehouseId)));
        assertEquals(0, new BigDecimal("3.000").compareTo(
                currentBalance(secondWarehouseId)));
    }

    @Test
    void shouldRejectStockMovementFromCashier() throws Exception {
        mockMvc.perform(post("/api/v1/inventory/movements")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "productId": %d,
                                    "warehouseId": %d,
                                    "type": "IN",
                                    "quantity": 1.000
                                }
                                """.formatted(productId, mainWarehouseId)))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectTransferFromCashier() throws Exception {
        stockIn(mainWarehouseId, "5.000");

        mockMvc.perform(post("/api/v1/inventory/transfers")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "productId": %d,
                                    "fromWarehouseId": %d,
                                    "toWarehouseId": %d,
                                    "quantity": 1.000
                                }
                                """.formatted(productId, mainWarehouseId, secondWarehouseId)))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReportLowStockProducts() throws Exception {
        stockIn(mainWarehouseId, "1.000");

        String response = mockMvc.perform(get("/api/v1/inventory/low-stock")
                        .param("warehouseId", String.valueOf(mainWarehouseId))
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertTrue(response.contains("INV-001"));
    }

    @Test
    void shouldAllowManagerToApproveNegativeStock() throws Exception {
        mockMvc.perform(post("/api/v1/inventory/movements")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "productId": %d,
                                    "warehouseId": %d,
                                    "type": "OUT",
                                    "quantity": 2.000,
                                    "reason": "stock correction",
                                    "allowNegativeStock": true
                                }
                                """.formatted(productId, mainWarehouseId)))
                .andExpect(status().isCreated());

        assertEquals(0, new BigDecimal("-2.000").compareTo(
                currentBalance(mainWarehouseId)));
    }

    private BigDecimal currentBalance(Long warehouseId) throws Exception {
        String response = mockMvc.perform(
                        get("/api/v1/inventory/balances/" + warehouseId + "/" + productId)
                                .header(HttpHeaders.AUTHORIZATION, bearerToken(manager)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return decimalValue(response, "quantity");
    }

    private void stockIn(Long warehouseId, String quantity) throws Exception {
        mockMvc.perform(post("/api/v1/inventory/movements")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "productId": %d,
                                    "warehouseId": %d,
                                    "type": "IN",
                                    "quantity": %s,
                                    "reason": "delivery"
                                }
                                """.formatted(productId, warehouseId, quantity)))
                .andExpect(status().isCreated());
    }

    private void stockOut(Long warehouseId, String quantity) throws Exception {
        mockMvc.perform(post("/api/v1/inventory/movements")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "productId": %d,
                                    "warehouseId": %d,
                                    "type": "OUT",
                                    "quantity": %s,
                                    "reason": "damaged"
                                }
                                """.formatted(productId, warehouseId, quantity)))
                .andExpect(status().isCreated());
    }

    private Long createCategory() throws Exception {
        String response = mockMvc.perform(post("/api/v1/categories")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Inventory Category\"}"))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return numberValue(response, "id");
    }

    private Long createProduct() throws Exception {
        String response = mockMvc.perform(post("/api/v1/products")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "sku": "INV-001",
                                    "name": "Inventory Product",
                                    "categoryId": %d,
                                    "sellingPrice": 20.00,
                                    "costPrice": 10.00,
                                    "minStockLevel": 5.00
                                }
                                """.formatted(categoryId)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return numberValue(response, "id");
    }

    private Long createWarehouse(String name) throws Exception {
        String response = mockMvc.perform(post("/api/v1/warehouses")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"" + name + "\", \"address\": \"test\"}"))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return numberValue(response, "id");
    }

    private AppUser createUser(String fullName, String email, Role role) {
        AppUser user = appUserRepository.save(new AppUser(
                fullName,
                email,
                passwordEncoder.encode(PASSWORD),
                role
        ));
        userIds.add(user.getId());
        return user;
    }

    private String bearerToken(AppUser user) throws Exception {
        String response = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"" + user.getEmail()
                                + "\", \"password\": \"" + PASSWORD + "\"}"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return "Bearer " + stringValue(response, "accessToken");
    }

    private String stringValue(String json, String field) {
        Matcher matcher = Pattern
                .compile("\"" + field + "\"\\s*:\\s*\"([^\"]+)\"")
                .matcher(json);
        if (!matcher.find()) {
            throw new IllegalStateException("Field " + field + " is missing");
        }
        return matcher.group(1);
    }

    private long numberValue(String json, String field) {
        Matcher matcher = Pattern
                .compile("\"" + field + "\"\\s*:\\s*(\\d+)")
                .matcher(json);
        if (!matcher.find()) {
            throw new IllegalStateException("Field " + field + " is missing");
        }
        return Long.parseLong(matcher.group(1));
    }

    private BigDecimal decimalValue(String json, String field) {
        Matcher matcher = Pattern
                .compile("\"" + field + "\"\\s*:\\s*(-?[0-9]+(?:\\.[0-9]+)?)")
                .matcher(json);
        if (!matcher.find()) {
            throw new IllegalStateException("Field " + field + " is missing");
        }
        return new BigDecimal(matcher.group(1));
    }
}
