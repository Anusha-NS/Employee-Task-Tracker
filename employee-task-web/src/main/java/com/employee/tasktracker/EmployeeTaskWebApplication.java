package com.employee.tasktracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * Main entry point for the standalone Spring MVC / JSP frontend (runs on port 8080).
 * Extends SpringBootServletInitializer so it can also be deployed as a WAR to external Tomcat.
 */
@SpringBootApplication
public class EmployeeTaskWebApplication extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(EmployeeTaskWebApplication.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(EmployeeTaskWebApplication.class, args);
    }
}
