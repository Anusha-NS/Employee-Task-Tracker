package com.employee.tasktracker.api.controller;

import com.employee.tasktracker.interfaces.DashboardInterface;
import com.employee.tasktracker.interfaces.EmployeeInterface;
import com.employee.tasktracker.model.Employee;
import com.employee.tasktracker.model.Task;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "Dashboard APIs", description = "Task summary statistics and recent tasks.")
public class DashboardApiController {

    private static final Logger logger = LoggerFactory.getLogger(DashboardApiController.class);

    private final DashboardInterface dashboardService;
    private final EmployeeInterface employeeService;

    public DashboardApiController(DashboardInterface dashboardService, EmployeeInterface employeeService) {
        this.dashboardService = dashboardService;
        this.employeeService = employeeService;
    }

    @GetMapping("/summary")
    @Operation(summary = "Dashboard Summary", description = "Returns total, pending, in-progress, and completed task counts for the logged-in employee.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Summary retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public ResponseEntity<Map<String, Object>> getSummary(Authentication authentication) {
        try {
            Employee employee = employeeService.getAuthenticatedEmployee(authentication);
            Map<String, Object> summary = dashboardService.getSummary(employee.getId());
            return buildResponse(HttpStatus.OK, true, "Dashboard summary loaded successfully.", summary);
        } catch (IllegalStateException ex) {
            return buildResponse(HttpStatus.UNAUTHORIZED, false, ex.getMessage(), null);
        } catch (Exception ex) {
            logger.error("Error loading dashboard summary: {}", ex.getMessage());
            return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, false, "Unable to load dashboard summary.", null);
        }
    }

    @GetMapping("/recent-tasks")
    @Operation(summary = "Recent Tasks", description = "Returns the 5 most recently created tasks for the logged-in employee.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recent tasks retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public ResponseEntity<Map<String, Object>> getRecentTasks(Authentication authentication) {
        try {
            Employee employee = employeeService.getAuthenticatedEmployee(authentication);
            List<Task> recentTasks = dashboardService.getRecentTasks(employee.getId());
            return buildResponse(HttpStatus.OK, true, "Recent tasks loaded successfully.", recentTasks);
        } catch (IllegalStateException ex) {
            return buildResponse(HttpStatus.UNAUTHORIZED, false, ex.getMessage(), null);
        } catch (Exception ex) {
            logger.error("Error loading recent tasks: {}", ex.getMessage());
            return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, false, "Unable to load recent tasks.", null);
        }
    }

    private ResponseEntity<Map<String, Object>> buildResponse(HttpStatus status, boolean success, String message, Object data) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", success);
        body.put("message", message);
        body.put("data", data);
        return ResponseEntity.status(status).body(body);
    }
}
