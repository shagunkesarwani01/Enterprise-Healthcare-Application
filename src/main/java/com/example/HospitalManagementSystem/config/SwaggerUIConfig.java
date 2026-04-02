package com.example.HospitalManagementSystem.config;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Marks this class as a source of bean definitions for the Spring context
@Configuration
// This annotation tells Swagger to use Basic Authentication
@SecurityScheme(
        name = "basicAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "basic"
)

public class SwaggerUIConfig {

    @Bean       // Registers the custom OpenAPI configuration as a managed Spring Bean
    public OpenAPI hospitalManagementOpenAPI() {        // Method to construct and provide the API metadata for the Swagger interface
        return new OpenAPI()        // Builds and returns the OpenAPI object containing title, description, version, and contact info
                .info(new Info()
                        .title("Hospital Management System API")
                        .description("RESTful API for managing hospital operations including patients, doctors, and appointments.")
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("API Support")
                                .email("support@hospital.com")));
    }
}

/*
@SecurityScheme(
        name = "basicAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "basic"
) - Defines Basic Authentication as the global security scheme for the API documentation
 */