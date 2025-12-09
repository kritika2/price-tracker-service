package com.pricetracker.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI/Swagger configuration.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Price Tracker API")
                        .version("1.0.0")
                        .description("""
                                E-commerce Price Tracking and Monitoring Service.
                                
                                ## Features
                                
                                - Track product prices from Amazon, Flipkart
                                - Automatic price updates every 6 hours
                                - Price history tracking
                                - Price drop alerts when target price is reached
                                
                                ## Supported Platforms
                                
                                - Amazon (amazon.com, amazon.in, etc.)
                                - Flipkart (flipkart.com)
                                """)
                        .contact(new Contact()
                                .name("Kritika Jain")
                                .email("jainkritika2@gmail.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Local Development Server")
                ));
    }
}
