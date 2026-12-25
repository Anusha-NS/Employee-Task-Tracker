package com.employee.tasktracker.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configures Swagger UI / OpenAPI 3 documentation metadata and API grouping tags.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI employeeTaskTrackerOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Employee Task Tracker API")
                        .version("1.0.0")
                        .description("Standalone REST API backend for Employee Task Tracker using session authentication and CSRF protection."))
                .servers(List.of(
                        new Server().url("http://localhost:8081").description("Standalone API Server")
                ))
                .tags(List.of(
                        new Tag().name("Authentication APIs").description("Employee login, logout, and current session APIs."),
                        new Tag().name("Task Management APIs").description("Create, view, update, change status, and delete employee tasks."),
                        new Tag().name("Dashboard APIs").description("Task summary statistics.")
                ));
    }
}
