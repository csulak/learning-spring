package com.concepts.learning_spring.university.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("University Management System API")
                .description("RESTful API for managing students, courses, and enrollments in a university system. " +
                           "This API provides comprehensive CRUD operations for administrative tasks and student enrollment management.")
                .version("1.0.0")
                .contact(new Contact()
                    .name("Learning Spring Team")
                    .email("support@learning-spring.com")
                    .url("https://github.com/learning-spring/university-api"))
                .license(new License()
                    .name("MIT License")
                    .url("https://opensource.org/licenses/MIT")))
            .servers(List.of(
                new Server()
                    .url("http://localhost:" + serverPort)
                    .description("Development server"),
                new Server()
                    .url("https://api.university.com")
                    .description("Production server (placeholder)")
            ));
    }
}
