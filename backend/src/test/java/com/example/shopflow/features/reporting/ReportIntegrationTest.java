package com.example.shopflow.features.reporting;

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
import java.time.Instant;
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
class ReportIntegrationTest {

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
    private String from;
    private String to;

    @BeforeEach
    void setUp() throws Exception {
        purge();
        manager = createUser("Report Manager", "rep-manager@shopflow.test", Role.MANAGER);
        cashier = createUser("Report Cashier", "rep-cashier@shopflow.test", Role.CASHIER);
        categoryId = createCategory();
        productId = createProduct();
        warehouseId = createWarehouse();
        stockIn("10.000");

        from = Instant.now().minusSeconds(120).toString();
        to = Instant.now().plusSeconds(120).toString();

        long saleId = confirmedSale("2.000");
        mockMvc.perform(post("/api/v1/sales/" + saleId + "/payments")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\": 40.00, \"paymentMethod\": \"CASH\"}"))
                .andExpect(status().isCreated());
    }

    @AfterEach
    void tearDown() {
        purge();
        userIds.clear();
    }

    @Test
    void shouldReportSalesSummaryForTheWindow() throws Exception {
        String response = mockMvc.perform(get("/api/v1/reports/sales-summary")
                        .param("from", from)
                        .param("to", to)
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.completedSales").value(1))
                .andReturn().getResponse().getContentAsString();

        assertEquals(0, new BigDecimal("40.00").compareTo(decimalValue(response, "netSales")));
    }

    @Test
    void shouldReportGrossProfitForTheWindow() throws Exception {
        String response = mockMvc.perform(get("/api/v1/reports/gross-profit")
                        .param("from", from)
                        .param("to", to)
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertEquals(0, new BigDecimal("40.00").compareTo(decimalValue(response, "revenue")));
        assertEquals(0, new BigDecimal("20.00").compareTo(decimalValue(response, "costOfGoods")));
        assertEquals(0, new BigDecimal("20.00").compareTo(decimalValue(response, "grossProfit")));
    }

    @Test
    void shouldReturnInventoryAndDashboardReports() throws Exception {
        mockMvc.perform(get("/api/v1/reports/inventory")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.lowStockProducts").isNumber());

        mockMvc.perform(get("/api/v1/reports/dashboard")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.todaySales.completedSales").isNumber());
    }

    @Test
    void shouldBlockCashierFromReports() throws Exception {
        mockMvc.perform(get("/api/v1/reports/sales-summary")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier)))
                .andExpect(status().isForbidden());
    }

    private long confirmedSale(String quantity) throws Exception {
        String created = mockMvc.perform(post("/api/v1/sales")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "warehouseId": %d,
                                    "items": [{"productId": %d, "quantity": %s}]
                                }
                                """.formatted(warehouseId, productId, quantity)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = numberValue(created);
        mockMvc.perform(post("/api/v1/sales/" + id + "/confirm")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier)))
                .andExpect(status().isOk());
        return id;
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
        jdbcTemplate.update("delete from payments where sale_id in "
                + "(select id from sales where warehouse_id in "
                + "(select id from warehouses where name = 'Report Warehouse'))");
        jdbcTemplate.update("delete from inventory_movements where product_id in "
                + "(select id from products where sku like 'REP-%')");
        jdbcTemplate.update("delete from inventory_movements where user_id in "
                + "(select id from app_users where email like '%@shopflow.test') "
                + "or approved_by in "
                + "(select id from app_users where email like '%@shopflow.test')");
        jdbcTemplate.update("delete from sale_items where sale_id in "
                + "(select id from sales where warehouse_id in "
                + "(select id from warehouses where name = 'Report Warehouse'))");
        jdbcTemplate.update("delete from sales where warehouse_id in "
                + "(select id from warehouses where name = 'Report Warehouse')");
        jdbcTemplate.update("delete from inventory_balances where product_id in "
                + "(select id from products where sku like 'REP-%')");
        jdbcTemplate.update("delete from products where sku like 'REP-%'");
        jdbcTemplate.update("delete from categories where name = 'Report Category'");
        jdbcTemplate.update("delete from warehouses where name = 'Report Warehouse'");
        jdbcTemplate.update("delete from refresh_tokens where user_id in "
                + "(select id from app_users where email like '%@shopflow.test')");
        jdbcTemplate.update("delete from app_users where email like '%@shopflow.test'");
    }

    private Long createCategory() throws Exception {
        String response = mockMvc.perform(post("/api/v1/categories")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Report Category\"}"))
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
                                    "sku": "REP-001",
                                    "name": "Report Product",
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
                        .content("{\"name\": \"Report Warehouse\"}"))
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
