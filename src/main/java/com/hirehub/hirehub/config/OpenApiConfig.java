package com.hirehub.hirehub.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI (Swagger) Configuration for HireHub.
 * Enables interactive API testing at /swagger-ui.html with JWT Bearer support.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI hirehubOpenAPI() {
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("HireHub API Documentation")
                        .description("Full-stack Recruitment Platform REST API documentation. Includes Candidate, Recruiter, and Admin operations with JWT stateless security.")
                        .version("1.0.0")
                        .contact(new Contact().name("HireHub Engineering Team"))
                        .license(new License().name("MIT License")))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Enter your JWT Bearer token obtained from /api/login to test authenticated endpoints.")));
    }
}
