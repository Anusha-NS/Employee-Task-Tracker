package com.employee.tasktracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the Employee Task Tracker REST API backend (runs on port 8081).
 */
@SpringBootApplication
public class EmployeeTaskApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmployeeTaskApiApplication.class, args);
    }
}
