package com.example.shopflow.features.settings;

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

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SettingsAuditIntegrationTest {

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

    @BeforeEach
    void setUp() throws Exception {
        jdbcTemplate.update("delete from audit_logs where action = 'SETTING_UPDATED'");
        jdbcTemplate.update("update app_settings set setting_value = 'ShopFlow' "
                + "where setting_key = 'store.name'");
        jdbcTemplate.update("update app_settings set updated_by = null "
                + "where updated_by in (select id from app_users "
                + "where email like '%@shopflow.test')");
        jdbcTemplate.update("delete from refresh_tokens where user_id in "
                + "(select id from app_users where email like '%@shopflow.test')");
        jdbcTemplate.update("delete from app_users where email like '%@shopflow.test'");
        manager = createUser("Settings Manager", "set-manager@shopflow.test", Role.MANAGER);
        cashier = createUser("Settings Cashier", "set-cashier@shopflow.test", Role.CASHIER);
    }

    @AfterEach
    void tearDown() {
        jdbcTemplate.update("delete from audit_logs where user_id in "
                + "(select id from app_users where email like '%@shopflow.test')");
        jdbcTemplate.update("update app_settings set setting_value = 'ShopFlow' "
                + "where setting_key = 'store.name'");
        jdbcTemplate.update("update app_settings set updated_by = null "
                + "where updated_by in (select id from app_users "
                + "where email like '%@shopflow.test')");
        jdbcTemplate.update("delete from refresh_tokens where user_id in "
                + "(select id from app_users where email like '%@shopflow.test')");
        userIds.forEach(appUserRepository::deleteById);
        userIds.clear();
    }

    @Test
    void shouldUpdateSettingAndWriteAnAuditEntry() throws Exception {
        mockMvc.perform(put("/api/v1/settings/store.name")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"value\": \"Badr Store\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.value").value("Badr Store"));

        mockMvc.perform(get("/api/v1/audit-logs")
                        .param("action", "SETTING_UPDATED")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].entityType").value("app_settings"));
    }

    @Test
    void shouldRejectInvalidSettingValue() throws Exception {
        mockMvc.perform(put("/api/v1/settings/tax.default-rate")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"value\": \"250\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldBlockCashierFromSettingsAndAuditLogs() throws Exception {
        mockMvc.perform(get("/api/v1/settings")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/audit-logs")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(cashier)))
                .andExpect(status().isForbidden());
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
}
