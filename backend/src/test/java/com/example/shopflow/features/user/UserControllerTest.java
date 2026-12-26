package com.example.shopflow.features.user;

import com.example.shopflow.features.user.application.UserService;
import com.example.shopflow.features.user.domain.Role;
import com.example.shopflow.features.user.presentation.UserController;
import com.example.shopflow.features.user.presentation.dto.CreateUserRequest;
import com.example.shopflow.features.user.presentation.dto.UserResponse;
import com.example.shopflow.shared.exception.ResourceNotFoundException;
import com.example.shopflow.shared.response.PageResponse;
import com.example.shopflow.shared.security.CurrentUserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private CurrentUserService currentUserService;

    @Test
    void shouldReturnPagedUsers() throws Exception {
        UserResponse user = new UserResponse(
                1L,
                "Ahmed Badr",
                "ahmed@shopflow.test",
                Role.MANAGER,
                true,
                Instant.now()
        );
        when(userService.getUsers(anyInt(), anyInt())).thenReturn(
                new PageResponse<>(List.of(user), 0, 20, 1, 1, true)
        );

        mockMvc.perform(get("/api/v1/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].email")
                        .value("ahmed@shopflow.test"))
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    void shouldCreateUser() throws Exception {
        UserResponse user = new UserResponse(
                2L,
                "New Cashier",
                "cashier@shopflow.test",
                Role.CASHIER,
                true,
                Instant.now()
        );
        when(userService.createUser(any(CreateUserRequest.class))).thenReturn(user);

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "fullName": "New Cashier",
                                    "email": "cashier@shopflow.test",
                                    "password": "Password123",
                                    "role": "CASHIER"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.role").value("CASHIER"));
    }

    @Test
    void shouldRejectInvalidCreateRequest() throws Exception {
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "fullName": "",
                                    "email": "not-an-email",
                                    "password": "short"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void shouldReturnNotFoundForMissingUser() throws Exception {
        when(userService.getUser(99L))
                .thenThrow(new ResourceNotFoundException("User not found"));

        mockMvc.perform(get("/api/v1/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found"));
    }
}
