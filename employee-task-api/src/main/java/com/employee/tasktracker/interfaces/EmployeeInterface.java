package com.employee.tasktracker.interfaces;

import com.employee.tasktracker.model.Employee;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

public interface EmployeeInterface {

    Employee getAuthenticatedEmployee(Authentication authentication);

    Employee registerEmployee(String employeeName, String email, String password, PasswordEncoder passwordEncoder);

    void initializeDefaultEmployee(PasswordEncoder passwordEncoder);
}
