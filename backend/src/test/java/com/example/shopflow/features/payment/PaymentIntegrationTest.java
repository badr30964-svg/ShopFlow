package com.example.shopflow.features.payment;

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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PaymentIntegrationTest {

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
    private Long customerId;

    @BeforeEach
    void setUp() throws Exception {
        purge();
        manager = createUser("Payment Manager", "pay-manager@shopflow.test", Role.MANAGER);
        cashier = createUser("Payment Cashier", "pay-cashier@shopflow.test", Role.CASHIER);
        categoryId = createCategory();
        productId = createProduct();
        warehouseId = createWarehouse();
        stockIn("20.000");
        customerId = createCustomer();
    }

    @AfterEach
    void tearDown() {
        purge();
        userIds.clear();
    }

    @Test
    void shouldTrackPartialPaymentsAndOutstandingBalance() throws Exception {
        long saleId = completedSale("2.000");

        mockMvc.perform(post("/api/v1/sales/" + saleId + "/payments")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\": 10.00, \"paymentMethod\": \"CASH\"}"))
                .andExpect(status().isCreated());

        String account = mockMvc.perform(get("/api/v1/customers/" + customerId + "/account")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.completedSales").value(1))
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertEquals(0, new BigDecimal("40.00").compareTo(decimalValue(account, "totalSales")));
        assertEquals(0, new BigDecimal("10.00").compareTo(decimalValue(account, "totalPaid")));
        assertEquals(0, new BigDecimal("30.00").compareTo(decimalValue(account, "outstandingBalance")));

        mockMvc.perform(post("/api/v1/sales/" + saleId + "/payments")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\": 30.00, \"paymentMethod\": \"CARD\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/customers/" + customerId + "/payments")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2));
    }

    @Test
    void shouldRejectPaymentAboveOutstandingBalance() throws Exception {
        long saleId = completedSale("1.000");

        mockMvc.perform(post("/api/v1/sales/" + saleId + "/payments")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\": 500.00, \"paymentMethod\": \"CASH\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectPaymentOnDraftSale() throws Exception {
        long saleId = draftSale("1.000");

        mockMvc.perform(post("/api/v1/sales/" + saleId + "/payments")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\": 5.00, \"paymentMethod\": \"CASH\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldLetCashierCreateCustomerButNotEditIt() throws Exception {
        String response = mockMvc.perform(post("/api/v1/customers")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\": \"Walk In Customer\", \"phone\": \"01000000000\"}"))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        long newCustomerId = numberValue(response, "id");

        mockMvc.perform(put("/api/v1/customers/" + newCustomerId)
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\": \"Renamed\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/v1/customers/" + newCustomerId)
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\": \"Renamed\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fullName").value("Renamed"));

        mockMvc.perform(patch("/api/v1/customers/" + newCustomerId + "/status")
                        .param("active", "false")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.active").value(false));
    }

    private long completedSale(String quantity) throws Exception {
        long saleId = draftSale(quantity);
        mockMvc.perform(post("/api/v1/sales/" + saleId + "/confirm")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier)))
                .andExpect(status().isOk());
        return saleId;
    }

    private long draftSale(String quantity) throws Exception {
        String response = mockMvc.perform(post("/api/v1/sales")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "warehouseId": %d,
                                    "customerId": %d,
                                    "items": [{"productId": %d, "quantity": %s}]
                                }
                                """.formatted(warehouseId, customerId, productId, quantity)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return numberValue(response, "id");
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
                + "(select id from warehouses where name = 'Payment Warehouse'))");
        jdbcTemplate.update("delete from inventory_movements where product_id in "
                + "(select id from products where sku like 'PAY-%')");
        jdbcTemplate.update("delete from inventory_movements where user_id in "
                + "(select id from app_users where email like '%@shopflow.test') "
                + "or approved_by in "
                + "(select id from app_users where email like '%@shopflow.test')");
        jdbcTemplate.update("delete from sale_items where sale_id in "
                + "(select id from sales where warehouse_id in "
                + "(select id from warehouses where name = 'Payment Warehouse'))");
        jdbcTemplate.update("delete from sales where warehouse_id in "
                + "(select id from warehouses where name = 'Payment Warehouse')");
        jdbcTemplate.update("delete from inventory_balances where product_id in "
                + "(select id from products where sku like 'PAY-%')");
        jdbcTemplate.update("delete from products where sku like 'PAY-%'");
        jdbcTemplate.update("delete from categories where name = 'Payment Category'");
        jdbcTemplate.update("delete from warehouses where name = 'Payment Warehouse'");
        jdbcTemplate.update("delete from customers where full_name in "
                + "('Payment Customer', 'Walk In Customer', 'Renamed')");
        jdbcTemplate.update("delete from refresh_tokens where user_id in "
                + "(select id from app_users where email like '%@shopflow.test')");
        jdbcTemplate.update("delete from app_users where email like '%@shopflow.test'");
    }

    private Long createCategory() throws Exception {
        String response = mockMvc.perform(post("/api/v1/categories")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Payment Category\"}"))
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
                                    "sku": "PAY-001",
                                    "name": "Payment Product",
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
                        .content("{\"name\": \"Payment Warehouse\"}"))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return numberValue(response, "id");
    }

    private Long createCustomer() throws Exception {
        String response = mockMvc.perform(post("/api/v1/customers")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\": \"Payment Customer\", \"phone\": \"01000000001\"}"))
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
