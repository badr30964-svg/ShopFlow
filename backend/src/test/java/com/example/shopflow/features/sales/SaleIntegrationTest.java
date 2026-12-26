package com.example.shopflow.features.sales;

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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SaleIntegrationTest {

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
    private Long warehouseId;

    @BeforeEach
    void setUp() throws Exception {
        purge();
        manager = createUser("Sales Manager", "sales-manager@shopflow.test", Role.MANAGER);
        cashier = createUser("Sales Cashier", "sales-cashier@shopflow.test", Role.CASHIER);
        categoryId = createCategory();
        productId = createProduct();
        warehouseId = createWarehouse();
        stockIn("10.000");
    }

    @AfterEach
    void tearDown() {
        purge();
        userIds.clear();
    }

    private void purge() {
        jdbcTemplate.update(
                "delete from inventory_movements where product_id in "
                        + "(select id from products where sku like 'SALE-%')");
        jdbcTemplate.update(
                "delete from inventory_movements where user_id in "
                        + "(select id from app_users where email like '%@shopflow.test') "
                        + "or approved_by in "
                        + "(select id from app_users where email like '%@shopflow.test')");
        jdbcTemplate.update(
                "delete from sale_items where sale_id in (select id from sales "
                        + "where warehouse_id in "
                        + "(select id from warehouses where name = 'Sales Warehouse'))");
        jdbcTemplate.update(
                "delete from sales where warehouse_id in "
                        + "(select id from warehouses where name = 'Sales Warehouse')");
        jdbcTemplate.update(
                "delete from inventory_balances where product_id in "
                        + "(select id from products where sku like 'SALE-%')");
        jdbcTemplate.update("delete from products where sku like 'SALE-%'");
        jdbcTemplate.update("delete from categories where name = 'Sales Category'");
        jdbcTemplate.update("delete from warehouses where name = 'Sales Warehouse'");
        jdbcTemplate.update(
                "delete from refresh_tokens where user_id in "
                        + "(select id from app_users where email like '%@shopflow.test')");
        jdbcTemplate.update(
                "delete from app_users where email like '%@shopflow.test'");
    }

    @Test
    void shouldCreateDraftSaleWithPricesFromTheCatalogue() throws Exception {
        String response = createDraftSale("2.000");

        assertEquals(0, new BigDecimal("40.00").compareTo(decimalValue(response, "subtotal")));
        assertEquals(0, new BigDecimal("40.00").compareTo(decimalValue(response, "totalAmount")));
        assertTrue(response.contains("DRAFT"));
        assertTrue(response.contains("SL-"));
    }

    @Test
    void shouldConfirmSaleAndReduceStock() throws Exception {
        long saleId = numberValue(createDraftSale("3.000"), "id");

        mockMvc.perform(post("/api/v1/sales/" + saleId + "/confirm")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("COMPLETED"));

        assertEquals(0, new BigDecimal("7.000").compareTo(currentStock()));

        String receipt = mockMvc.perform(get("/api/v1/sales/" + saleId + "/receipt")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.storeName").value("ShopFlow"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertTrue(receipt.contains("Sales Product"));
        assertEquals(0, new BigDecimal("60.00").compareTo(decimalValue(receipt, "totalAmount")));
    }

    @Test
    void shouldRejectConfirmationWhenStockIsInsufficient() throws Exception {
        long saleId = numberValue(createDraftSale("50.000"), "id");

        mockMvc.perform(post("/api/v1/sales/" + saleId + "/confirm")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Insufficient stock for Sales Product"));
    }

    @Test
    void shouldUpdateAndRemoveSaleItems() throws Exception {
        long saleId = numberValue(createDraftSale("1.000"), "id");
        long itemId = numberValue(createDraftSaleItemId(saleId), "id");

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .patch("/api/v1/sales/" + saleId + "/items/" + itemId)
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\": 4.000}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.subtotal").value(80.00));

        mockMvc.perform(delete("/api/v1/sales/" + saleId + "/items/" + itemId)
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items.length()").value(0));
    }

    @Test
    void shouldRejectDiscountFromCashierAndAllowItFromManager() throws Exception {
        long saleId = numberValue(createDraftSale("2.000"), "id");

        mockMvc.perform(put("/api/v1/sales/" + saleId + "/discount")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"discountAmount\": 5.00}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/v1/sales/" + saleId + "/discount")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"discountAmount\": 5.00}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalAmount").value(35.00));
    }

    @Test
    void shouldRejectDiscountAboveSubtotal() throws Exception {
        long saleId = numberValue(createDraftSale("1.000"), "id");

        mockMvc.perform(put("/api/v1/sales/" + saleId + "/discount")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"discountAmount\": 500.00}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldListSalesHistory() throws Exception {
        createDraftSale("1.000");

        mockMvc.perform(get("/api/v1/sales")
                        .param("warehouseId", String.valueOf(warehouseId))
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    private String createDraftSale(String quantity) throws Exception {
        return mockMvc.perform(post("/api/v1/sales")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "warehouseId": %d,
                                    "items": [
                                        {"productId": %d, "quantity": %s}
                                    ]
                                }
                                """.formatted(warehouseId, productId, quantity)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
    }

    private String createDraftSaleItemId(long saleId) throws Exception {
        String response = mockMvc.perform(post("/api/v1/sales/" + saleId + "/items")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\": " + productId + ", \"quantity\": 1.000}"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return response;
    }

    private BigDecimal currentStock() throws Exception {
        String response = mockMvc.perform(
                        get("/api/v1/inventory/balances/" + warehouseId + "/" + productId)
                                .header(HttpHeaders.AUTHORIZATION, bearerToken(manager)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return decimalValue(response, "quantity");
    }

    private void stockIn(String quantity) throws Exception {
        mockMvc.perform(post("/api/v1/inventory/movements")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "productId": %d,
                                    "warehouseId": %d,
                                    "type": "IN",
                                    "quantity": %s
                                }
                                """.formatted(productId, warehouseId, quantity)))
                .andExpect(status().isCreated());
    }

    private Long createCategory() throws Exception {
        String response = mockMvc.perform(post("/api/v1/categories")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Sales Category\"}"))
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
                                    "sku": "SALE-001",
                                    "name": "Sales Product",
                                    "categoryId": %d,
                                    "sellingPrice": 20.00,
                                    "costPrice": 10.00,
                                    "minStockLevel": 1.00
                                }
                                """.formatted(categoryId)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return numberValue(response, "id");
    }

    private Long createWarehouse() throws Exception {
        String response = mockMvc.perform(post("/api/v1/warehouses")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Sales Warehouse\"}"))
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
