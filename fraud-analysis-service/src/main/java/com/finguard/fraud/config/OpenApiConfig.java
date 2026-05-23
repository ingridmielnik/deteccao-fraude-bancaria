package com.finguard.fraud.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Fraud Analysis Service API")
                        .version("1.0.0")
                        .description("Analyzes transactions using heuristic rules and local AI for fraud detection")
                        .license(new License().name("MIT"))
                        .contact(new Contact().name("FinGuard AI")));
    }
}
