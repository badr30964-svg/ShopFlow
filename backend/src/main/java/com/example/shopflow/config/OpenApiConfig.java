package com.example.shopflow.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI shopFlowOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("ShopFlow API")
                        .description("REST API documentation for the ShopFlow inventory and sales management system.")
                        .version("1.0.0"));
    }
}