package com.example.shopflow.features.purchase;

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
class PurchaseIntegrationTest {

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

    @BeforeEach
    void setUp() throws Exception {
        purge();
        manager = createUser("Purchase Manager", "pur-manager@shopflow.test", Role.MANAGER);
        cashier = createUser("Purchase Cashier", "pur-cashier@shopflow.test", Role.CASHIER);
        categoryId = createCategory();
        productId = createProduct();
        warehouseId = createWarehouse();
        supplierId = createSupplier();
    }

    @AfterEach
    void tearDown() {
        purge();
        userIds.clear();
    }

    @Test
    void shouldReceiveGoodsPartiallyThenFully() throws Exception {
        long purchaseId = createPurchase("10.000", "8.00");
        long itemId = firstItemId(getPurchase(purchaseId));

        mockMvc.perform(post("/api/v1/purchases/" + purchaseId + "/order")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ORDERED"));

        mockMvc.perform(post("/api/v1/purchases/" + purchaseId + "/receipts")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "supplierInvoiceNumber": "SUP-778",
                                    "items": [{"purchaseItemId": %d, "quantity": 4.000}]
                                }
                                """.formatted(itemId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PARTIALLY_RECEIVED"))
                .andExpect(jsonPath("$.data.supplierInvoiceNumber").value("SUP-778"));

        assertEquals(0, new BigDecimal("4.000").compareTo(currentStock()));

        mockMvc.perform(post("/api/v1/purchases/" + purchaseId + "/receipts")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "items": [{"purchaseItemId": %d, "quantity": 6.000}]
                                }
                                """.formatted(itemId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("RECEIVED"));

        assertEquals(0, new BigDecimal("10.000").compareTo(currentStock()));

        mockMvc.perform(get("/api/v1/purchases/" + purchaseId + "/receipts")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2));

        String product = mockMvc.perform(get("/api/v1/products/" + productId)
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        assertEquals(0, new BigDecimal("8.00").compareTo(decimalValue(product, "costPrice")));
    }

    @Test
    void shouldRejectReceiptAboveOrderedQuantity() throws Exception {
        long purchaseId = createPurchase("5.000", "8.00");
        long itemId = firstItemId(getPurchase(purchaseId));

        mockMvc.perform(post("/api/v1/purchases/" + purchaseId + "/order")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/purchases/" + purchaseId + "/receipts")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "items": [{"purchaseItemId": %d, "quantity": 9.000}]
                                }
                                """.formatted(itemId)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectReceivingDraftPurchase() throws Exception {
        long purchaseId = createPurchase("2.000", "8.00");
        long itemId = firstItemId(getPurchase(purchaseId));

        mockMvc.perform(post("/api/v1/purchases/" + purchaseId + "/receipts")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "items": [{"purchaseItemId": %d, "quantity": 1.000}]
                                }
                                """.formatted(itemId)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldBlockCashierFromSupplierAndPurchaseEndpoints() throws Exception {
        mockMvc.perform(get("/api/v1/suppliers")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier)))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/purchases")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "supplierId": %d,
                                    "warehouseId": %d,
                                    "items": [{"productId": %d, "quantity": 1.000, "unitCost": 8.00}]
                                }
                                """.formatted(supplierId, warehouseId, productId)))
                .andExpect(status().isForbidden());
    }

    private long createPurchase(String quantity, String unitCost) throws Exception {
        String response = mockMvc.perform(post("/api/v1/purchases")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "supplierId": %d,
                                    "warehouseId": %d,
                                    "items": [{"productId": %d, "quantity": %s, "unitCost": %s}]
                                }
                                """.formatted(supplierId, warehouseId, productId, quantity, unitCost)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return numberValue(response, "id");
    }

    private String getPurchase(long purchaseId) throws Exception {
        return mockMvc.perform(get("/api/v1/purchases/" + purchaseId)
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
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

    private void purge() {
        jdbcTemplate.update("delete from inventory_movements where purchase_id in "
                + "(select id from purchases where warehouse_id in "
                + "(select id from warehouses where name = 'Purchase Warehouse'))");
        jdbcTemplate.update("delete from inventory_movements where product_id in "
                + "(select id from products where sku like 'PUR-%')");
        jdbcTemplate.update("delete from purchase_items where purchase_id in "
                + "(select id from purchases where warehouse_id in "
                + "(select id from warehouses where name = 'Purchase Warehouse'))");
        jdbcTemplate.update("delete from purchases where warehouse_id in "
                + "(select id from warehouses where name = 'Purchase Warehouse')");
        jdbcTemplate.update("delete from inventory_balances where product_id in "
                + "(select id from products where sku like 'PUR-%')");
        jdbcTemplate.update("delete from products where sku like 'PUR-%'");
        jdbcTemplate.update("delete from categories where name = 'Purchase Category'");
        jdbcTemplate.update("delete from warehouses where name = 'Purchase Warehouse'");
        jdbcTemplate.update("delete from suppliers where name = 'Purchase Supplier'");
        jdbcTemplate.update("delete from refresh_tokens where user_id in "
                + "(select id from app_users where email like '%@shopflow.test')");
        jdbcTemplate.update("delete from app_users where email like '%@shopflow.test'");
    }

    private Long createCategory() throws Exception {
        String response = mockMvc.perform(post("/api/v1/categories")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Purchase Category\"}"))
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
                                    "sku": "PUR-001",
                                    "name": "Purchase Product",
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
                        .content("{\"name\": \"Purchase Warehouse\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return numberValue(response, "id");
    }

    private Long createSupplier() throws Exception {
        String response = mockMvc.perform(post("/api/v1/suppliers")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Purchase Supplier\", \"phone\": \"01000000002\"}"))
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

    private long firstItemId(String json) {
        int itemsIndex = json.indexOf("\"items\"");
        if (itemsIndex < 0) {
            throw new IllegalStateException("items are missing");
        }
        Matcher matcher = Pattern.compile("\"id\"\\s*:\\s*(\\d+)")
                .matcher(json.substring(itemsIndex));
        if (!matcher.find()) {
            throw new IllegalStateException("Purchase item id is missing");
        }
        return Long.parseLong(matcher.group(1));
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
