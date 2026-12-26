package com.example.shopflow.shared.validation;

import com.example.shopflow.ShopflowApplication;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = ShopflowApplication.class)
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Import(ApiValidationIntegrationTest.ValidationTestController.class)
@WithMockUser
class ApiValidationIntegrationTest {


    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldAcceptValidRequest() throws Exception {
        mockMvc.perform(post("/test/validation")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Ahmed",
                                    "email": "ahmed@example.com"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(content().string("valid request"));
    }

    @Test
    void shouldRejectRequestWithBlankName() throws Exception {
        mockMvc.perform(post("/test/validation")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "",
                                    "email": "ahmed@example.com"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors[0].field").value("name"))
                .andExpect(jsonPath("$.errors[0].message")
                        .value("Name is required"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.path").value("/test/validation"));
    }

    @Test
    void shouldRejectRequestWithMissingParameter() throws Exception {
        mockMvc.perform(get("/test/required-parameter"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message")
                        .value("Required request parameter is missing"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors").isEmpty())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.path")
                        .value("/test/required-parameter"));
    }

    @Test
    void shouldRejectRequestWithNameExceedingMaxLength() throws Exception {
        String longName = "A".repeat(51);

        mockMvc.perform(post("/test/validation")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "%s",
                                    "email": "ahmed@example.com"
                                }
                                """.formatted(longName)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors[0].field").value("name"))
                .andExpect(jsonPath("$.errors[0].message")
                        .value("Name must not exceed 50 characters"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.path").value("/test/validation"));
    }

    @Test
    void shouldRejectRequestWithInvalidParameterType() throws Exception {
        mockMvc.perform(get("/test/required-parameter")
                        .param("id", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message")
                        .value("Invalid request parameter type"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors").isEmpty())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.path")
                        .value("/test/required-parameter"));
    }

    @Test
    void shouldRejectRequestWithBlankEmail() throws Exception {
        mockMvc.perform(post("/test/validation")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Ahmed",
                                    "email": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors[0].field").value("email"))
                .andExpect(jsonPath("$.errors[0].message")
                        .value("Email is required"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.path").value("/test/validation"));
    }
    @Test
    void shouldReturnMultipleValidationErrors() throws Exception {
        mockMvc.perform(post("/test/validation")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "",
                                "email": ""
                            }
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.length()").value(2))
                .andExpect(jsonPath("$.errors[*].field")
                        .value(containsInAnyOrder("name", "email")))
                .andExpect(jsonPath("$.errors[*].message")
                        .value(containsInAnyOrder(
                                "Name is required",
                                "Email is required"
                        )))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.path").value("/test/validation"));
    }

    @Test
    void shouldRejectRequestWithInvalidEmail() throws Exception {
        mockMvc.perform(post("/test/validation")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Ahmed",
                                    "email": "invalid-email"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors[0].field").value("email"))
                .andExpect(jsonPath("$.errors[0].message")
                        .value("Email must be valid"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.path").value("/test/validation"));
    }

    @Test
    void shouldRejectRequestWithPageExceedingMaxValue() throws Exception {
        mockMvc.perform(get("/test/page")
                        .param("page", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors[0].field")
                        .value("page"))
                .andExpect(jsonPath("$.errors[0].message")
                        .value("Page must not exceed 100"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.path").value("/test/page"));
    }

    @Test
    void shouldRejectRequestWithInvalidPage() throws Exception {
        mockMvc.perform(get("/test/page")
                        .param("page", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors[0].field")
                        .value("page"))
                .andExpect(jsonPath("$.errors[0].message")
                        .value("Page must be at least 1"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.path").value("/test/page"));
    }

    @Test
    void shouldRejectRequestWithInvalidJson() throws Exception {
        mockMvc.perform(post("/test/validation")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Ahmed"
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message")
                        .value("Invalid request body"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors").isEmpty())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.path").value("/test/validation"));
    }

    @RestController
    @Validated
    static class ValidationTestController {

        @PostMapping("/test/validation")
        public String validateRequest(
                @Valid @RequestBody ValidationTestRequest request
        ) {
            return "valid request";
        }

        @GetMapping("/test/required-parameter")
        public String requiredParameter(
                @RequestParam(name = "id", required = true)
                Long id
        ) {
            return "valid request";
        }

        @GetMapping("/test/page")
        public String getPage(
                @RequestParam
                @Min(value = 1, message = "Page must be at least 1")
                @Max(value = 100, message = "Page must not exceed 100")
                int page
        ) {
            return "valid page";
        }
    }

    record ValidationTestRequest(
            @NotBlank(message = "Name is required")
            @Size(max = 50, message = "Name must not exceed 50 characters")
            String name,

            @NotBlank(message = "Email is required")
            @Email(message = "Email must be valid")
            String email
    ) {
    }
}