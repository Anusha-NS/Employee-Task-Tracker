package com.employee.tasktracker.api.controller;

import com.employee.tasktracker.interfaces.EmployeeInterface;
import com.employee.tasktracker.model.Employee;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * REST controller handling employee registration, login, logout, and current session profile.
 * All endpoints return a consistent JSON structure: { success, message, data }.
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication APIs", description = "Employee registration, login, logout, and current session APIs.")
public class AuthApiController {

    private static final Logger logger = LoggerFactory.getLogger(AuthApiController.class);

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final EmployeeInterface employeeService;
    private final PasswordEncoder passwordEncoder;

    public AuthApiController(AuthenticationManager authenticationManager,
                             SecurityContextRepository securityContextRepository,
                             EmployeeInterface employeeService,
                             PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.employeeService = employeeService;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    @Operation(
            summary = "Register Employee",
            description = "Creates a new employee account in MongoDB with a BCrypt-encoded password.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "New employee details",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "RegisterRequest",
                                    value = "{\n  \"employeeName\": \"Jane Smith\",\n  \"email\": \"jane.smith@company.com\",\n  \"password\": \"Password@123\"\n}"
                            )
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Employee registered successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "409", description = "Email already exists")
    })
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, String> payload) {
        try {
            String employeeName = payload != null ? payload.get("employeeName") : null;
            String email = payload != null ? payload.get("email") : null;
            String password = payload != null ? payload.get("password") : null;

            Employee saved = employeeService.registerEmployee(employeeName, email, password, passwordEncoder);
            return buildResponse(HttpStatus.CREATED, true, "Employee registered successfully.", buildSafeEmployeeData(saved));
        } catch (IllegalArgumentException ex) {
            return buildResponse(HttpStatus.BAD_REQUEST, false, ex.getMessage(), null);
        } catch (IllegalStateException ex) {
            return buildResponse(HttpStatus.CONFLICT, false, ex.getMessage(), null);
        } catch (Exception ex) {
            logger.error("Registration error: {}", ex.getMessage());
            return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, false, "Unable to register employee.", null);
        }
    }

    @PostMapping("/login")
    @Operation(
            summary = "Employee Login",
            description = "Authenticates an employee using email and password and creates an HTTP session.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Employee login credentials",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "LoginRequest",
                                    value = "{\n  \"email\": \"john.doe@company.com\",\n  \"password\": \"Password@123\"\n}"
                            )
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login successful"),
            @ApiResponse(responseCode = "400", description = "Missing email or password"),
            @ApiResponse(responseCode = "401", description = "Invalid email or password")
    })
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> credentials,
                                                     HttpServletRequest request,
                                                     HttpServletResponse response) {
        try {
            String email = credentials != null ? credentials.get("email") : null;
            String password = credentials != null ? credentials.get("password") : null;

            if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
                return buildResponse(HttpStatus.BAD_REQUEST, false, "Email address and password are required.", null);
            }

            // Verify email & password via Spring Security (calls EmployeeImplementation + BCrypt).
            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(email.trim(), password);
            Authentication authentication = authenticationManager.authenticate(authToken);

            // Prevent session fixation by rotating the session ID after successful login.
            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) {
                request.changeSessionId();
            } else {
                request.getSession(true);
            }

            // Persist the authenticated context into the server-side HTTP session.
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
            securityContextRepository.saveContext(context, request, response);

            Employee employee = employeeService.getAuthenticatedEmployee(authentication);
            return buildResponse(HttpStatus.OK, true, "Login successful.", buildSafeEmployeeData(employee));

        } catch (BadCredentialsException ex) {
            return buildResponse(HttpStatus.UNAUTHORIZED, false, "Invalid email address or password.", null);
        } catch (Exception ex) {
            logger.error("Login error: {}", ex.getMessage());
            return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, false, "Unable to process login request.", null);
        }
    }

    @PostMapping("/logout")
    @Operation(summary = "Employee Logout", description = "Invalidates the current employee session.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Logout successful")
    })
    public ResponseEntity<Map<String, Object>> logout(HttpServletRequest request) {
        try {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            SecurityContextHolder.clearContext();
            return buildResponse(HttpStatus.OK, true, "You have been logged out successfully.", null);
        } catch (Exception ex) {
            logger.error("Logout error: {}", ex.getMessage());
            return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, false, "Unable to log out right now.", null);
        }
    }

    @GetMapping("/me")
    @Operation(summary = "Current Employee Info", description = "Returns the authenticated employee profile without password.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Employee details retrieved"),
            @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public ResponseEntity<Map<String, Object>> getCurrentEmployee(Authentication authentication) {
        try {
            Employee employee = employeeService.getAuthenticatedEmployee(authentication);
            return buildResponse(HttpStatus.OK, true, "Employee profile loaded successfully.", buildSafeEmployeeData(employee));
        } catch (IllegalStateException ex) {
            return buildResponse(HttpStatus.UNAUTHORIZED, false, "Authentication required. Please log in.", null);
        } catch (Exception ex) {
            logger.error("Error loading current employee: {}", ex.getMessage());
            return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, false, "Unable to load employee profile.", null);
        }
    }

    /** Builds a safe employee response map without ever exposing the password field. */
    private Map<String, Object> buildSafeEmployeeData(Employee employee) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", employee.getId());
        data.put("employeeName", employee.getEmployeeName());
        data.put("email", employee.getEmail());
        data.put("createdAt", employee.getCreatedAt());
        return data;
    }

    /** Formats all API responses into a consistent { success, message, data } payload. */
    private ResponseEntity<Map<String, Object>> buildResponse(HttpStatus status, boolean success, String message, Object data) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", success);
        body.put("message", message);
        body.put("data", data);
        return ResponseEntity.status(status).body(body);
    }
}
