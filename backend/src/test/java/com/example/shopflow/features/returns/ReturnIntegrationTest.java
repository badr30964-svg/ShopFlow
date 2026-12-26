package com.example.shopflow.features.returns;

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
class ReturnIntegrationTest {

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
    private long saleId;
    private long saleItemId;

    @BeforeEach
    void setUp() throws Exception {
        purge();
        manager = createUser("Return Manager", "ret-manager@shopflow.test", Role.MANAGER);
        cashier = createUser("Return Cashier", "ret-cashier@shopflow.test", Role.CASHIER);
        categoryId = createCategory();
        productId = createProduct();
        warehouseId = createWarehouse();
        supplierId = createSupplier();
        stockIn("10.000");
        saleId = confirmedSale("3.000");
        saleItemId = firstItemId(getSale());
    }

    @AfterEach
    void tearDown() {
        purge();
        userIds.clear();
    }

    @Test
    void shouldRunTheReturnWorkflowAndRestock() throws Exception {
        String created = mockMvc.perform(post("/api/v1/returns/sales/" + saleId)
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "reason": "damaged on arrival",
                                    "items": [{"saleItemId": %d, "quantity": 1.000}]
                                }
                                """.formatted(saleItemId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("REQUESTED"))
                .andReturn().getResponse().getContentAsString();
        long returnId = numberValue(created, "id");
        assertEquals(0, new BigDecimal("20.00").compareTo(decimalValue(created, "refundAmount")));

        mockMvc.perform(post("/api/v1/returns/" + returnId + "/approve")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"inspectionResult\": \"ok\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/returns/" + returnId + "/approve")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"inspectionResult\": \"resellable\", \"restock\": true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("APPROVED"));

        mockMvc.perform(post("/api/v1/returns/" + returnId + "/complete")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("COMPLETED"));

        assertEquals(0, new BigDecimal("8.000").compareTo(currentStock()));

        mockMvc.perform(get("/api/v1/returns")
                        .param("saleId", String.valueOf(saleId))
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    void shouldRejectReturnAboveSoldQuantity() throws Exception {
        mockMvc.perform(post("/api/v1/returns/sales/" + saleId)
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "reason": "too many",
                                    "items": [{"saleItemId": %d, "quantity": 9.000}]
                                }
                                """.formatted(saleItemId)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnGoodsToSupplierAndReduceStock() throws Exception {
        long purchaseId = receivedPurchase("4.000");

        mockMvc.perform(post("/api/v1/purchases/" + purchaseId + "/returns")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "reason": "wrong item delivered",
                                    "items": [{"productId": %d, "quantity": 1.000}]
                                }
                                """.formatted(productId)))
                .andExpect(status().isCreated());

        assertEquals(0, new BigDecimal("10.000").compareTo(currentStock()));
    }

    private long receivedPurchase(String quantity) throws Exception {
        String created = mockMvc.perform(post("/api/v1/purchases")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "supplierId": %d,
                                    "warehouseId": %d,
                                    "items": [{"productId": %d, "quantity": %s, "unitCost": 8.00}]
                                }
                                """.formatted(supplierId, warehouseId, productId, quantity)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long purchaseId = numberValue(created, "id");
        long purchaseItemId = firstItemId(created);

        mockMvc.perform(post("/api/v1/purchases/" + purchaseId + "/order")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/purchases/" + purchaseId + "/receipts")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "items": [{"purchaseItemId": %d, "quantity": %s}]
                                }
                                """.formatted(purchaseItemId, quantity)))
                .andExpect(status().isOk());
        return purchaseId;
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
        long id = numberValue(created, "id");
        mockMvc.perform(post("/api/v1/sales/" + id + "/confirm")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier)))
                .andExpect(status().isOk());
        return id;
    }

    private String getSale() throws Exception {
        return mockMvc.perform(get("/api/v1/sales/" + saleId)
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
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

    private BigDecimal currentStock() throws Exception {
        String response = mockMvc.perform(
                        get("/api/v1/inventory/balances/" + warehouseId + "/" + productId)
                                .header(HttpHeaders.AUTHORIZATION, bearerToken(manager)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return decimalValue(response, "quantity");
    }

    private void purge() {
        jdbcTemplate.update("delete from sales_return_items where return_id in "
                + "(select id from sales_returns where sale_id in "
                + "(select id from sales where warehouse_id in "
                + "(select id from warehouses where name = 'Return Warehouse')))");
        jdbcTemplate.update("delete from sales_returns where sale_id in "
                + "(select id from sales where warehouse_id in "
                + "(select id from warehouses where name = 'Return Warehouse'))");
        jdbcTemplate.update("delete from purchase_return_items where return_id in "
                + "(select id from purchase_returns where purchase_id in "
                + "(select id from purchases where warehouse_id in "
                + "(select id from warehouses where name = 'Return Warehouse')))");
        jdbcTemplate.update("delete from purchase_returns where purchase_id in "
                + "(select id from purchases where warehouse_id in "
                + "(select id from warehouses where name = 'Return Warehouse'))");
        jdbcTemplate.update("delete from payments where sale_id in "
                + "(select id from sales where warehouse_id in "
                + "(select id from warehouses where name = 'Return Warehouse'))");
        jdbcTemplate.update("delete from inventory_movements where product_id in "
                + "(select id from products where sku like 'RET-%')");
        jdbcTemplate.update("delete from inventory_movements where user_id in "
                + "(select id from app_users where email like '%@shopflow.test') "
                + "or approved_by in "
                + "(select id from app_users where email like '%@shopflow.test')");
        jdbcTemplate.update("delete from sale_items where sale_id in "
                + "(select id from sales where warehouse_id in "
                + "(select id from warehouses where name = 'Return Warehouse'))");
        jdbcTemplate.update("delete from sales where warehouse_id in "
                + "(select id from warehouses where name = 'Return Warehouse')");
        jdbcTemplate.update("delete from purchase_items where purchase_id in "
                + "(select id from purchases where warehouse_id in "
                + "(select id from warehouses where name = 'Return Warehouse'))");
        jdbcTemplate.update("delete from purchases where warehouse_id in "
                + "(select id from warehouses where name = 'Return Warehouse')");
        jdbcTemplate.update("delete from inventory_balances where product_id in "
                + "(select id from products where sku like 'RET-%')");
        jdbcTemplate.update("delete from products where sku like 'RET-%'");
        jdbcTemplate.update("delete from categories where name = 'Return Category'");
        jdbcTemplate.update("delete from warehouses where name = 'Return Warehouse'");
        jdbcTemplate.update("delete from suppliers where name = 'Return Supplier'");
        jdbcTemplate.update("delete from refresh_tokens where user_id in "
                + "(select id from app_users where email like '%@shopflow.test')");
        jdbcTemplate.update("delete from app_users where email like '%@shopflow.test'");
    }

    private Long createCategory() throws Exception {
        String response = mockMvc.perform(post("/api/v1/categories")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Return Category\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return numberValue(response, "id");
    }

    private Long createProduct() throws Exception {
        String response = mockMvc.perform(post("/api/v1/products")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "sku": "RET-001",
                                    "name": "Return Product",
                                    "categoryId": %d,
                                    "sellingPrice": 20.00,
                                    "costPrice": 10.00,
                                    "minStockLevel": 1.00
                                }
                                """.formatted(categoryId)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return numberValue(response, "id");
    }

    private Long createWarehouse() throws Exception {
        String response = mockMvc.perform(post("/api/v1/warehouses")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Return Warehouse\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return numberValue(response, "id");
    }

    private Long createSupplier() throws Exception {
        String response = mockMvc.perform(post("/api/v1/suppliers")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Return Supplier\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return numberValue(response, "id");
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
        return "Bearer " + stringValue(response, "accessToken");
    }

    private String stringValue(String json, String field) {
        Matcher matcher = Pattern.compile("\"" + field + "\"\\s*:\\s*\"([^\"]+)\"")
                .matcher(json);
        if (!matcher.find()) {
            throw new IllegalStateException("Field " + field + " is missing");
        }
        return matcher.group(1);
    }

    private long numberValue(String json, String field) {
        Matcher matcher = Pattern.compile("\"" + field + "\"\\s*:\\s*(\\d+)")
                .matcher(json);
        if (!matcher.find()) {
            throw new IllegalStateException("Field " + field + " is missing");
        }
        return Long.parseLong(matcher.group(1));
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
