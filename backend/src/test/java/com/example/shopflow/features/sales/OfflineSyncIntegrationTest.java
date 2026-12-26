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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OfflineSyncIntegrationTest {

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
        manager = createUser("Sync Manager", "sync-manager@shopflow.test", Role.MANAGER);
        cashier = createUser("Sync Cashier", "sync-cashier@shopflow.test", Role.CASHIER);
        categoryId = createCategory();
        productId = createProduct();
        warehouseId = createWarehouse();
        stockIn("5.000");
    }

    @AfterEach
    void tearDown() {
        purge();
        userIds.clear();
    }

    @Test
    void shouldSyncAnOfflineSaleOnlyOnce() throws Exception {
        String body = syncBody("11111111-1111-1111-1111-111111111111", "2.000");

        mockMvc.perform(post("/api/v1/sales/sync")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].status").value("SYNCED"));

        assertEquals(0, new BigDecimal("3.000").compareTo(currentStock()));

        mockMvc.perform(post("/api/v1/sales/sync")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].status").value("DUPLICATE"));

        assertEquals(0, new BigDecimal("3.000").compareTo(currentStock()));
    }

    @Test
    void shouldReportConflictWhenStockIsNotEnough() throws Exception {
        mockMvc.perform(post("/api/v1/sales/sync")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(syncBody("22222222-2222-2222-2222-222222222222", "9.000")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].status").value("CONFLICT"));

        assertEquals(0, new BigDecimal("5.000").compareTo(currentStock()));
    }

    private String syncBody(String clientTransactionId, String quantity) {
        return """
                {
                    "sales": [
                        {
                            "clientTransactionId": "%s",
                            "warehouseId": %d,
                            "items": [{"productId": %d, "quantity": %s}]
                        }
                    ]
                }
                """.formatted(clientTransactionId, warehouseId, productId, quantity);
    }

    private BigDecimal currentStock() throws Exception {
        String response = mockMvc.perform(
                        get("/api/v1/inventory/balances/" + warehouseId + "/" + productId)
                                .header(HttpHeaders.AUTHORIZATION, bearerToken(manager)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Matcher matcher = Pattern.compile("\"quantity\"\\s*:\\s*(-?[0-9.]+)")
                .matcher(response);
        if (!matcher.find()) {
            throw new IllegalStateException("quantity is missing");
        }
        return new BigDecimal(matcher.group(1));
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

    private void purge() {
        jdbcTemplate.update("delete from inventory_movements where product_id in "
                + "(select id from products where sku like 'SYNC-%')");
        jdbcTemplate.update("delete from inventory_movements where user_id in "
                + "(select id from app_users where email like '%@shopflow.test') "
                + "or approved_by in "
                + "(select id from app_users where email like '%@shopflow.test')");
        jdbcTemplate.update("delete from sale_items where sale_id in "
                + "(select id from sales where warehouse_id in "
                + "(select id from warehouses where name = 'Sync Warehouse'))");
        jdbcTemplate.update("delete from sales where warehouse_id in "
                + "(select id from warehouses where name = 'Sync Warehouse')");
        jdbcTemplate.update("delete from inventory_balances where product_id in "
                + "(select id from products where sku like 'SYNC-%')");
        jdbcTemplate.update("delete from products where sku like 'SYNC-%'");
        jdbcTemplate.update("delete from categories where name = 'Sync Category'");
        jdbcTemplate.update("delete from warehouses where name = 'Sync Warehouse'");
        jdbcTemplate.update("delete from refresh_tokens where user_id in "
                + "(select id from app_users where email like '%@shopflow.test')");
        jdbcTemplate.update("delete from app_users where email like '%@shopflow.test'");
    }

    private Long createCategory() throws Exception {
        String response = mockMvc.perform(post("/api/v1/categories")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Sync Category\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return numberValue(response);
    }

    private Long createProduct() throws Exception {
        String response = mockMvc.perform(post("/api/v1/products")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "sku": "SYNC-001",
                                    "name": "Sync Product",
                                    "categoryId": %d,
                                    "sellingPrice": 20.00,
                                    "costPrice": 10.00,
                                    "minStockLevel": 1.00
                                }
                                """.formatted(categoryId)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return numberValue(response);
    }

    private Long createWarehouse() throws Exception {
        String response = mockMvc.perform(post("/api/v1/warehouses")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Sync Warehouse\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return numberValue(response);
    }

    private AppUser createUser(String fullName, String email, Role role) {
        AppUser user = appUserRepository.save(new AppUser(
                fullName, email, passwordEncoder.encode(PASSWORD), role));
        userIds.add(user.getId());
        return user;
    }

    private String bearerToken(AppUser user) throws Exception {
        String response = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"" + user.getEmail()
                                + "\", \"password\": \"" + PASSWORD + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Matcher matcher = Pattern.compile("\"accessToken\"\\s*:\\s*\"([^\"]+)\"")
                .matcher(response);
        if (!matcher.find()) {
            throw new IllegalStateException("accessToken is missing");
        }
        return "Bearer " + matcher.group(1);
    }

    private long numberValue(String json) {
        Matcher matcher = Pattern.compile("\"id\"\\s*:\\s*(\\d+)").matcher(json);
        if (!matcher.find()) {
            throw new IllegalStateException("id is missing");
        }
        return Long.parseLong(matcher.group(1));
    }
}
