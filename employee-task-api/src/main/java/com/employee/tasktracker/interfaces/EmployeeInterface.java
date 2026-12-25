package com.employee.tasktracker.interfaces;

import com.employee.tasktracker.model.Employee;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Business contract for employee lookup, registration, and default account seeding.
 */
public interface EmployeeInterface {

    /** Returns the Employee document for the currently authenticated session user. */
    Employee getAuthenticatedEmployee(Authentication authentication);

    /** Validates and registers a new employee with a BCrypt-hashed password. */
    Employee registerEmployee(String employeeName, String email, String password, PasswordEncoder passwordEncoder);

    /** Creates a default employee account on startup if it does not already exist. */
    void initializeDefaultEmployee(PasswordEncoder passwordEncoder);
}
