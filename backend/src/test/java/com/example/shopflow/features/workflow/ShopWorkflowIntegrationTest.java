package com.example.shopflow.features.workflow;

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
class ShopWorkflowIntegrationTest {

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
    private Long supplierId;
    private Long customerId;
    private String from;
    private String to;

    @BeforeEach
    void setUp() throws Exception {
        purge();
        manager = createUser("Flow Manager", "flow-manager@shopflow.test", Role.MANAGER);
        cashier = createUser("Flow Cashier", "flow-cashier@shopflow.test", Role.CASHIER);
        categoryId = postForId("/api/v1/categories", manager, "{\"name\": \"Flow Category\"}");
        warehouseId = postForId("/api/v1/warehouses", manager,
                "{\"name\": \"Flow Warehouse\"}");
        supplierId = postForId("/api/v1/suppliers", manager,
                "{\"name\": \"Flow Supplier\"}");
        customerId = postForId("/api/v1/customers", cashier,
                "{\"fullName\": \"Flow Customer\", \"phone\": \"01000000003\"}");
        productId = postForId("/api/v1/products", manager, """
                {
                    "sku": "FLOW-001",
                    "name": "Flow Product",
                    "categoryId": %d,
                    "sellingPrice": 20.00,
                    "costPrice": 10.00,
                    "minStockLevel": 1.00
                }
                """.formatted(categoryId));
        from = Instant.now().minusSeconds(120).toString();
        to = Instant.now().plusSeconds(120).toString();
    }

    @AfterEach
    void tearDown() {
        purge();
        userIds.clear();
    }

    @Test
    void shouldRunTheWholeShopCycleFromPurchaseToReport() throws Exception {
        long purchaseId = postForId("/api/v1/purchases", manager, """
                {
                    "supplierId": %d,
                    "warehouseId": %d,
                    "items": [{"productId": %d, "quantity": 10.000, "unitCost": 8.00}]
                }
                """.formatted(supplierId, warehouseId, productId));
        long purchaseItemId = firstItemId(getJson("/api/v1/purchases/" + purchaseId, manager));

        mockMvc.perform(post("/api/v1/purchases/" + purchaseId + "/order")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/purchases/" + purchaseId + "/receipts")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "supplierInvoiceNumber": "FLOW-INV-1",
                                    "items": [{"purchaseItemId": %d, "quantity": 10.000}]
                                }
                                """.formatted(purchaseItemId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("RECEIVED"));

        assertEquals(0, new BigDecimal("10.000").compareTo(stock()));

        long saleId = postForId("/api/v1/sales", cashier, """
                {
                    "warehouseId": %d,
                    "customerId": %d,
                    "items": [{"productId": %d, "quantity": 2.000}]
                }
                """.formatted(warehouseId, customerId, productId));

        mockMvc.perform(post("/api/v1/sales/" + saleId + "/confirm")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("COMPLETED"));

        assertEquals(0, new BigDecimal("8.000").compareTo(stock()));

        mockMvc.perform(post("/api/v1/sales/" + saleId + "/payments")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\": 40.00, \"paymentMethod\": \"CASH\"}"))
                .andExpect(status().isCreated());

        long saleItemId = firstItemId(getJson("/api/v1/sales/" + saleId, cashier));
        long returnId = postForId("/api/v1/returns/sales/" + saleId, cashier, """
                {
                    "reason": "customer changed mind",
                    "items": [{"saleItemId": %d, "quantity": 1.000}]
                }
                """.formatted(saleItemId));

        mockMvc.perform(post("/api/v1/returns/" + returnId + "/approve")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"inspectionResult\": \"resellable\", \"restock\": true}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/returns/" + returnId + "/complete")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager)))
                .andExpect(status().isOk());

        assertEquals(0, new BigDecimal("9.000").compareTo(stock()));

        mockMvc.perform(get("/api/v1/customers/" + customerId + "/account")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.completedSales").value(1))
                .andExpect(jsonPath("$.data.outstandingBalance").value(0.00));

        String grossProfit = getJson(
                "/api/v1/reports/gross-profit?from=" + from + "&to=" + to,
                manager
        );
        assertEquals(0, new BigDecimal("40.00").compareTo(decimalValue(grossProfit, "revenue")));
        assertEquals(0, new BigDecimal("16.00").compareTo(decimalValue(grossProfit, "costOfGoods")));
        assertEquals(0, new BigDecimal("24.00").compareTo(decimalValue(grossProfit, "grossProfit")));

        String salesSummary = getJson(
                "/api/v1/reports/sales-summary?from=" + from + "&to=" + to,
                manager
        );
        assertEquals(0, new BigDecimal("40.00").compareTo(decimalValue(salesSummary, "netSales")));

        mockMvc.perform(get("/api/v1/reports/returns-summary?from=" + from + "&to=" + to)
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.completedReturns").value(1));
    }

    private BigDecimal stock() throws Exception {
        String response = getJson(
                "/api/v1/inventory/balances/" + warehouseId + "/" + productId,
                manager
        );
        return decimalValue(response, "quantity");
    }

    private String getJson(String path, AppUser user) throws Exception {
        return mockMvc.perform(get(path)
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(user)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    private long postForId(String path, AppUser user, String body) throws Exception {
        String response = mockMvc.perform(post(path)
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().is2xxSuccessful())
                .andReturn().getResponse().getContentAsString();
        return numberValue(response);
    }

    private long firstItemId(String json) {
        int itemsIndex = json.indexOf("\"items\"");
        if (itemsIndex < 0) {
            throw new IllegalStateException("items are missing");
        }
        Matcher matcher = Pattern.compile("\"id\"\\s*:\\s*(\\d+)")
                .matcher(json.substring(itemsIndex));
        if (!matcher.find()) {
            throw new IllegalStateException("Item id is missing");
        }
        return Long.parseLong(matcher.group(1));
    }

    private void purge() {
        jdbcTemplate.update("delete from sales_return_items where return_id in "
                + "(select id from sales_returns where sale_id in (select id from sales "
                + "where warehouse_id in (select id from warehouses where name = 'Flow Warehouse')))");
        jdbcTemplate.update("delete from sales_returns where sale_id in (select id from sales "
                + "where warehouse_id in (select id from warehouses where name = 'Flow Warehouse'))");
        jdbcTemplate.update("delete from purchase_return_items where return_id in "
                + "(select id from purchase_returns where purchase_id in (select id from purchases "
                + "where warehouse_id in (select id from warehouses where name = 'Flow Warehouse')))");
        jdbcTemplate.update("delete from purchase_returns where purchase_id in "
                + "(select id from purchases where warehouse_id in "
                + "(select id from warehouses where name = 'Flow Warehouse'))");
        jdbcTemplate.update("delete from payments where sale_id in (select id from sales "
                + "where warehouse_id in (select id from warehouses where name = 'Flow Warehouse'))");
        jdbcTemplate.update("delete from inventory_movements where product_id in "
                + "(select id from products where sku like 'FLOW-%')");
        jdbcTemplate.update("delete from inventory_movements where user_id in "
                + "(select id from app_users where email like '%@shopflow.test') "
                + "or approved_by in (select id from app_users where email like '%@shopflow.test')");
        jdbcTemplate.update("delete from sale_items where sale_id in (select id from sales "
                + "where warehouse_id in (select id from warehouses where name = 'Flow Warehouse'))");
        jdbcTemplate.update("delete from sales where warehouse_id in "
                + "(select id from warehouses where name = 'Flow Warehouse')");
        jdbcTemplate.update("delete from purchase_items where purchase_id in "
                + "(select id from purchases where warehouse_id in "
                + "(select id from warehouses where name = 'Flow Warehouse'))");
        jdbcTemplate.update("delete from purchases where warehouse_id in "
                + "(select id from warehouses where name = 'Flow Warehouse')");
        jdbcTemplate.update("delete from inventory_balances where product_id in "
                + "(select id from products where sku like 'FLOW-%')");
        jdbcTemplate.update("delete from products where sku like 'FLOW-%'");
        jdbcTemplate.update("delete from categories where name = 'Flow Category'");
        jdbcTemplate.update("delete from warehouses where name = 'Flow Warehouse'");
        jdbcTemplate.update("delete from suppliers where name = 'Flow Supplier'");
        jdbcTemplate.update("delete from customers where full_name = 'Flow Customer'");
        jdbcTemplate.update("delete from audit_logs where user_id in "
                + "(select id from app_users where email like '%@shopflow.test')");
        jdbcTemplate.update("delete from refresh_tokens where user_id in "
                + "(select id from app_users where email like '%@shopflow.test')");
        jdbcTemplate.update("delete from app_users where email like '%@shopflow.test'");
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
