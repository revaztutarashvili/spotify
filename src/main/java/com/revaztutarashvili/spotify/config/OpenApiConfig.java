package com.revaztutarashvili.spotify.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                // API Info
                .info(new Info()
                        .title("Spotify-Type Application API")
                        .version("v1.0.0")
                        .description("This is the official API documentation for the Spotify-Type Spring Boot application. " +
                                "It provides a comprehensive list of available endpoints.")
                        .contact(new Contact()
                                .name("Revaz Tutarashvili")
                                .email("contact@revaztutarashvili.com")
                                .url("https://github.com/revaztutarashvili")))
                // Add global security requirement
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                // Define security scheme
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                        )
                );
    }
}