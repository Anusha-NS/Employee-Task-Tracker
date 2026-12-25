package com.employee.tasktracker.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * MongoDB document representing an employee account in the "Employee" collection.
 * No role field is used because all authenticated employees have equal access to their own tasks.
 */
@Document(collection = "Employee")
public class Employee {

    @Id
    private String id;

    private String employeeName;

    /** Unique email used as the login username. */
    @NotBlank(message = "Email address is required")
    @Email(message = "Please enter a valid email address")
    @Indexed(unique = true)
    private String email;

    /** BCrypt-hashed password; accepted on input but never returned in JSON responses. */
    @NotBlank(message = "Password is required")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    private LocalDateTime createdAt;

    public Employee() {
    }

    public Employee(String employeeName, String email, String password, LocalDateTime createdAt) {
        this.employeeName = employeeName;
        this.email = email;
        this.password = password;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    public String getPassword() {
        return password;
    }

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    public void setPassword(String password) {
        this.password = password;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
