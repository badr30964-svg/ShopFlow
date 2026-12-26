package com.example.shopflow.features.authentication;

import com.example.shopflow.features.authentication.application.AuthenticationService;
import com.example.shopflow.features.authentication.application.InvalidRefreshTokenException;
import com.example.shopflow.features.authentication.presentation.AuthController;
import com.example.shopflow.features.authentication.presentation.dto.AuthenticatedUserResponse;
import com.example.shopflow.features.authentication.presentation.dto.LoginRequest;
import com.example.shopflow.features.authentication.presentation.dto.LoginResponse;
import com.example.shopflow.features.user.domain.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthenticationService authenticationService;

    @Test
    void shouldReturn200WhenLoginIsSuccessful() throws Exception {

        LoginResponse response = new LoginResponse(
                "access-token",
                "refresh-token",
                "Bearer",
                new AuthenticatedUserResponse(
                        1L,
                        "Ahmed Badr",
                        "ahmed@example.com",
                        Role.MANAGER
                )
        );

        when(authenticationService.login(any(LoginRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "ahmed@example.com",
                                    "password": "correct-password"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success")
                        .value(true))
                .andExpect(jsonPath("$.message")
                        .value("Login successful"))
                .andExpect(jsonPath("$.data.accessToken")
                        .value("access-token"))
                .andExpect(jsonPath("$.data.refreshToken")
                        .value("refresh-token"))
                .andExpect(jsonPath("$.data.tokenType")
                        .value("Bearer"))
                .andExpect(jsonPath("$.data.user.id")
                        .value(1))
                .andExpect(jsonPath("$.data.user.role")
                        .value("MANAGER"));

        verify(authenticationService).login(any(LoginRequest.class));
    }

    @Test
    void shouldReturn401WhenCredentialsAreInvalid() throws Exception {

        when(authenticationService.login(any(LoginRequest.class)))
                .thenThrow(new BadCredentialsException(
                        "Invalid email or password"
                ));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "ahmed@example.com",
                                    "password": "wrong-password"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message")
                        .value("Invalid email or password"))
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void shouldReturn400WhenEmailIsInvalid() throws Exception {

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "invalid-email",
                                    "password": "correct-password"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message")
                        .value("Validation failed"));
    }

    @Test
    void shouldReturn400WhenPasswordIsBlank() throws Exception {

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "ahmed@example.com",
                                    "password": "   "
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success")
                        .value(false))
                .andExpect(jsonPath("$.message")
                        .value("Validation failed"));
    }

    @Test
    void shouldReturn200whenRefreshTokenIsValid() throws Exception{
        LoginResponse response= new LoginResponse(
                "new-access-token",
                "valid-refresh-token",
                "Bearer",
                new AuthenticatedUserResponse(
                        1L,
                        "Ahmed Badr",
                        "ahmed@example.com",
                        Role.MANAGER
                )
        );
        when(authenticationService.refresh("valid-refresh-token"))
                .thenReturn(response);
        mockMvc.perform(post("/api/v1/auth/refresh")
                .contentType( MediaType.APPLICATION_JSON)
                .content("""
                            {
                            "refreshToken": "valid-refresh-token"
                            }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Token refreshed successfully"))
                .andExpect(jsonPath("$.data.accessToken")
                        .value("new-access-token"))
                .andExpect(jsonPath("$.data.refreshToken")
                        .value("valid-refresh-token"))
                .andExpect(jsonPath("$.data.tokenType")
                        .value("Bearer"));
        verify(authenticationService).refresh("valid-refresh-token");
    }

    @Test
    void shouldReturn401whenRefreshTokenIsInvalid() throws Exception{
        when(authenticationService.refresh("invalid-refresh-token"))
                .thenThrow(new InvalidRefreshTokenException());

        mockMvc.perform(post("/api/v1/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON).content("""
                            {
                            "refreshToken": "invalid-refresh-token"
                            }
                        """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message")
                        .value("Invalid or expired refresh token"))
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void shouldReturn400whenRefreshTokenIsBlank() throws Exception{
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON).content("""
                            {
                            "refreshToken": "   "
                            }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message")
                        .value("Validation failed"));
        verifyNoInteractions(authenticationService);
    }

    @Test
    void shouldReturn200whenLogoutIsSuccessful() throws Exception{
        mockMvc.perform(post("/api/v1/auth/logout")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                        "refreshToken": "valid-refresh-token"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Logout successful"));
        verify(authenticationService).logout("valid-refresh-token");
    }

    @Test
    void shouldReturn400whenLogoutTokenIsBlank() throws Exception{
        mockMvc.perform(post("/api/v1/auth/logout")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "refreshToken": "valid-refresh-token"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Logout successful"));
        verify(authenticationService).logout("valid-refresh-token");
    }

}