package com.employee.tasktracker.implementation;

import com.employee.tasktracker.interfaces.EmployeeInterface;
import com.employee.tasktracker.model.Employee;
import com.employee.tasktracker.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Collections;

@Component
public class EmployeeImplementation implements EmployeeInterface, UserDetailsService {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeImplementation.class);

    private final EmployeeRepository employeeRepository;

    @Value("${app.seed.employee.name:John Doe}")
    private String defaultEmployeeName;

    @Value("${app.seed.employee.email:john.doe@company.com}")
    private String defaultEmployeeEmail;

    @Value("${app.seed.employee.password:Password@123}")
    private String defaultEmployeePassword;

    public EmployeeImplementation(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        if (email == null || email.isBlank()) {
            throw new UsernameNotFoundException("Email address is required.");
        }

        Employee employee = employeeRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Invalid email or password."));

        return User.builder()
                .username(employee.getEmail())
                .password(employee.getPassword())
                .authorities(Collections.emptyList())
                .build();
    }

    @Override
    public Employee getAuthenticatedEmployee(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalStateException("Employee is not authenticated.");
        }
        return employeeRepository.findByEmailIgnoreCase(authentication.getName().trim())
                .orElseThrow(() -> new IllegalStateException("Authenticated employee record not found."));
    }

    @Override
    public Employee registerEmployee(String employeeName, String email, String password, PasswordEncoder passwordEncoder) {
        if (employeeName == null || employeeName.trim().isEmpty()) {
            throw new IllegalArgumentException("Employee name is required.");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email address is required.");
        }
        String normalizedEmail = email.trim().toLowerCase();
        if (!normalizedEmail.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters long.");
        }
        if (employeeRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalStateException("An account with this email address already exists.");
        }

        Employee employee = new Employee(
                employeeName.trim(),
                normalizedEmail,
                passwordEncoder.encode(password),
                LocalDateTime.now()
        );
        return employeeRepository.save(employee);
    }

    @Override
    public void initializeDefaultEmployee(PasswordEncoder passwordEncoder) {
        try {
            String normalizedEmail = defaultEmployeeEmail.trim().toLowerCase();
            if (!employeeRepository.existsByEmailIgnoreCase(normalizedEmail)) {
                Employee employee = new Employee(
                        defaultEmployeeName.trim(),
                        normalizedEmail,
                        passwordEncoder.encode(defaultEmployeePassword),
                        LocalDateTime.now()
                );
                employeeRepository.save(employee);
                logger.info("Initialized default employee account: {}", employee.getEmail());
            }
        } catch (Exception ex) {
            logger.error("Unable to initialize default employee account: {}", ex.getMessage());
        }
    }
}
