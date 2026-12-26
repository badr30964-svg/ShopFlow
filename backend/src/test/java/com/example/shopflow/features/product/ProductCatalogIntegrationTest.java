package com.example.shopflow.features.product;

import com.example.shopflow.features.authentication.infrastructure.RefreshTokenRepository;
import com.example.shopflow.features.product.domain.Category;
import com.example.shopflow.features.product.domain.Product;
import com.example.shopflow.features.product.infrastructure.CategoryRepository;
import com.example.shopflow.features.product.infrastructure.ProductRepository;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductCatalogIntegrationTest {

    private static final String PASSWORD = "Password123";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final List<Long> userIds = new ArrayList<>();
    private final List<Long> productIds = new ArrayList<>();
    private final List<Long> categoryIds = new ArrayList<>();

    private AppUser manager;
    private AppUser cashier;

    @BeforeEach
    void setUp() {
        manager = createUser("Catalog Manager", "catalog-manager@shopflow.test", Role.MANAGER);
        cashier = createUser("Catalog Cashier", "catalog-cashier@shopflow.test", Role.CASHIER);
    }

    @AfterEach
    void tearDown() {
        productIds.forEach(productRepository::deleteById);
        categoryIds.forEach(categoryRepository::deleteById);
        productIds.clear();
        categoryIds.clear();
        refreshTokenRepository.deleteAll();
        userIds.forEach(appUserRepository::deleteById);
        userIds.clear();
    }

    @Test
    void shouldCreateCategoryAndProductAndReadThemAsCashier() throws Exception {
        long categoryId = createCategory("Electronics");
        long productId = createProduct(categoryId, "ELEC-001", "Laptop");

        mockMvc.perform(get("/api/v1/products")
                        .param("search", "laptop")
                        .param("categoryId", String.valueOf(categoryId))
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].sku").value("ELEC-001"))
                .andExpect(jsonPath("$.data.content[0].category.id").value(categoryId));

        mockMvc.perform(get("/api/v1/products/" + productId)
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Laptop"));
    }

    @Test
    void shouldRejectProductCreationByCashier() throws Exception {
        mockMvc.perform(post("/api/v1/products")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "sku": "ELEC-999",
                                    "name": "Forbidden",
                                    "sellingPrice": 10.00,
                                    "costPrice": 5.00,
                                    "minStockLevel": 1.00
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectDuplicateSku() throws Exception {
        long categoryId = createCategory("Electronics");
        createProduct(categoryId, "ELEC-002", "Monitor");

        mockMvc.perform(post("/api/v1/products")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "sku": "ELEC-002",
                                    "name": "Duplicate",
                                    "sellingPrice": 10.00,
                                    "costPrice": 5.00,
                                    "minStockLevel": 1.00
                                }
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldRejectDeletingCategoryUsedByProducts() throws Exception {
        long categoryId = createCategory("In Use");
        createProduct(categoryId, "ELEC-003", "Keyboard");

        mockMvc.perform(delete("/api/v1/categories/" + categoryId)
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager)))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldDeleteUnusedCategory() throws Exception {
        long categoryId = createCategory("Temporary");

        mockMvc.perform(delete("/api/v1/categories/" + categoryId)
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager)))
                .andExpect(status().isNoContent());
    }

    private long createCategory(String name) throws Exception {
        String response = mockMvc.perform(post("/api/v1/categories")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"" + name + "\", \"description\": \"test\"}"))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        long id = numberValue(response, "id");
        categoryIds.add(id);
        return id;
    }

    private long createProduct(long categoryId, String sku, String name) throws Exception {
        String response = mockMvc.perform(post("/api/v1/products")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "sku": "%s",
                                    "name": "%s",
                                    "categoryId": %d,
                                    "sellingPrice": 1500.00,
                                    "costPrice": 1200.00,
                                    "minStockLevel": 2.00
                                }
                                """.formatted(sku, name, categoryId)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        long id = numberValue(response, "id");
        productIds.add(id);
        return id;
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
}
