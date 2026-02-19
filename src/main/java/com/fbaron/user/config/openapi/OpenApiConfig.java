package com.fbaron.user.config.openapi;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI configuration for the User Management API.
 */
@Configuration
public class OpenApiConfig {

    @Value("${openapi.local-url:http://localhost:8080}")
    private String localUrl;

    // dev, prod URLs

    /**
     * Configures the OpenAPI specification for the API.
     *
     * @return OpenAPI configuration
     */
    @Bean
    public OpenAPI openAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("User Management API")
                        .description("REST API for User Management backend. " +
                                "RESTful API for user management with complete CRUD (Create, Read, Update, Delete) operations.")
                        .version("v1.0")
                        .contact(new Contact()
                                .name("Ferney Estupiñán Barón")
                                .email("ferney.estupinanb@gmail.com")
                                .url("https://www.fbaron.com"))
                        .license(new License()
                                .name("MIT")))
                .servers(List.of(
                        new Server()
                                .url(localUrl)
                                .description("Local development server")
                ));
    }

}
