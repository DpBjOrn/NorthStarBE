package com.test.northstarbe.shared;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI northStarApi() {
        return new OpenAPI().info(new Info()
                .title("NorthStar Bill Calculation API")
                .version("v1")
                .description("Customer, transaction, pricing-rule, and billing APIs."));
    }
}
