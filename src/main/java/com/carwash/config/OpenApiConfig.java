package com.carwash.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI carwashOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Car Wash Management API")
                        .description("REST API for vehicle wash center management — orders, services, payments")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Car Wash Team")
                                .email("paulfrias96@gmail.com")));
    }
}
