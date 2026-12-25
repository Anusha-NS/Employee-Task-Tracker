package com.employee.tasktracker.api.controller;

import com.employee.tasktracker.enums.TaskStatus;
import com.employee.tasktracker.interfaces.EmployeeInterface;
import com.employee.tasktracker.interfaces.TaskInterface;
import com.employee.tasktracker.model.Employee;
import com.employee.tasktracker.model.Task;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * REST controller for creating, viewing, updating, changing status, and deleting tasks.
 * All endpoints resolve the current employee from the session and enforce task ownership.
 */
@RestController
@RequestMapping("/api/tasks")
@Tag(name = "Task Management APIs", description = "Create, view, update, change status, and delete employee tasks.")
public class TaskApiController {

    private static final Logger logger = LoggerFactory.getLogger(TaskApiController.class);

    private final TaskInterface taskService;
    private final EmployeeInterface employeeService;

    public TaskApiController(TaskInterface taskService, EmployeeInterface employeeService) {
        this.taskService = taskService;
        this.employeeService = employeeService;
    }

    @PostMapping
    @Operation(
            summary = "Create Task",
            description = "Creates a new task associated with the currently authenticated employee.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Task details",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "CreateTaskRequest",
                                    value = "{\n  \"title\": \"Prepare Project Report\",\n  \"description\": \"Compile weekly status report\",\n  \"status\": \"Pending\",\n  \"dueDate\": \"2026-12-25\"\n}"
                            )
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Task created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid task input"),
            @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public ResponseEntity<Map<String, Object>> createTask(@Valid @RequestBody Task task,
                                                          BindingResult bindingResult,
                                                          Authentication authentication) {
        try {
            if (bindingResult.hasErrors()) {
                String errorMessage = bindingResult.getAllErrors().get(0).getDefaultMessage();
                return buildResponse(HttpStatus.BAD_REQUEST, false, errorMessage, null);
            }
            Employee employee = employeeService.getAuthenticatedEmployee(authentication);
            Task created = taskService.createTask(task, employee.getId());
            return buildResponse(HttpStatus.CREATED, true, "Task created successfully.", created);
        } catch (IllegalArgumentException ex) {
            return buildResponse(HttpStatus.BAD_REQUEST, false, ex.getMessage(), null);
        } catch (IllegalStateException ex) {
            return buildResponse(HttpStatus.UNAUTHORIZED, false, ex.getMessage(), null);
        } catch (Exception ex) {
            logger.error("Error creating task: {}", ex.getMessage());
            return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, false, "Unable to save task.", null);
        }
    }

    @GetMapping
    @Operation(summary = "List My Tasks", description = "Returns all tasks belonging to the authenticated employee with optional search and status filter.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tasks retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid status filter"),
            @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public ResponseEntity<Map<String, Object>> getTasks(
            @Parameter(description = "Filter by status: Pending, In Progress, Completed, or ALL")
            @RequestParam(required = false) String status,
            @Parameter(description = "Search by task ID, title, or description")
            @RequestParam(required = false) String search,
            Authentication authentication) {
        try {
            Employee employee = employeeService.getAuthenticatedEmployee(authentication);
            List<Task> tasks = taskService.getTasksForEmployee(employee.getId(), status, search);
            return buildResponse(HttpStatus.OK, true, "Tasks loaded successfully.", tasks);
        } catch (IllegalArgumentException ex) {
            return buildResponse(HttpStatus.BAD_REQUEST, false, ex.getMessage(), null);
        } catch (IllegalStateException ex) {
            return buildResponse(HttpStatus.UNAUTHORIZED, false, ex.getMessage(), null);
        } catch (Exception ex) {
            logger.error("Error loading tasks: {}", ex.getMessage());
            return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, false, "Unable to load tasks.", null);
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get Task By ID", description = "Returns details for a specific task owned by the authenticated employee.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Task found"),
            @ApiResponse(responseCode = "404", description = "Task not found or access denied"),
            @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public ResponseEntity<Map<String, Object>> getTaskById(
            @Parameter(description = "Task ID") @PathVariable String id,
            Authentication authentication) {
        try {
            Employee employee = employeeService.getAuthenticatedEmployee(authentication);
            Task task = taskService.getTaskByIdForEmployee(id, employee.getId());
            return buildResponse(HttpStatus.OK, true, "Task loaded successfully.", task);
        } catch (NoSuchElementException ex) {
            return buildResponse(HttpStatus.NOT_FOUND, false, ex.getMessage(), null);
        } catch (IllegalArgumentException ex) {
            return buildResponse(HttpStatus.BAD_REQUEST, false, ex.getMessage(), null);
        } catch (IllegalStateException ex) {
            return buildResponse(HttpStatus.UNAUTHORIZED, false, ex.getMessage(), null);
        } catch (Exception ex) {
            logger.error("Error loading task {}: {}", id, ex.getMessage());
            return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, false, "Unable to load task details.", null);
        }
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update Task",
            description = "Updates title, description, status, and due date for a task owned by the authenticated employee.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Updated task details",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "UpdateTaskRequest",
                                    value = "{\n  \"title\": \"Prepare Project Report\",\n  \"description\": \"Finalize and send report\",\n  \"status\": \"In Progress\",\n  \"dueDate\": \"2026-12-25\"\n}"
                            )
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Task updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid task data"),
            @ApiResponse(responseCode = "404", description = "Task not found or access denied"),
            @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public ResponseEntity<Map<String, Object>> updateTask(
            @Parameter(description = "Task ID") @PathVariable String id,
            @Valid @RequestBody Task task,
            BindingResult bindingResult,
            Authentication authentication) {
        try {
            if (bindingResult.hasErrors()) {
                String errorMessage = bindingResult.getAllErrors().get(0).getDefaultMessage();
                return buildResponse(HttpStatus.BAD_REQUEST, false, errorMessage, null);
            }
            Employee employee = employeeService.getAuthenticatedEmployee(authentication);
            Task updated = taskService.updateTask(id, task, employee.getId());
            return buildResponse(HttpStatus.OK, true, "Task updated successfully.", updated);
        } catch (NoSuchElementException ex) {
            return buildResponse(HttpStatus.NOT_FOUND, false, ex.getMessage(), null);
        } catch (IllegalArgumentException ex) {
            return buildResponse(HttpStatus.BAD_REQUEST, false, ex.getMessage(), null);
        } catch (IllegalStateException ex) {
            return buildResponse(HttpStatus.UNAUTHORIZED, false, ex.getMessage(), null);
        } catch (Exception ex) {
            logger.error("Error updating task {}: {}", id, ex.getMessage());
            return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, false, "Unable to update task.", null);
        }
    }

    @PatchMapping("/{id}/status")
    @Operation(
            summary = "Update Task Status",
            description = "Updates only the status of a task owned by the authenticated employee.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "New task status (Pending, In Progress, or Completed)",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "UpdateStatusRequest",
                                    value = "{\n  \"status\": \"In Progress\"\n}"
                            )
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Task status updated"),
            @ApiResponse(responseCode = "400", description = "Invalid status value"),
            @ApiResponse(responseCode = "404", description = "Task not found or access denied"),
            @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public ResponseEntity<Map<String, Object>> updateTaskStatus(
            @Parameter(description = "Task ID") @PathVariable String id,
            @RequestBody Map<String, String> payload,
            Authentication authentication) {
        try {
            String statusValue = payload != null ? payload.get("status") : null;
            if (statusValue == null || statusValue.isBlank()) {
                return buildResponse(HttpStatus.BAD_REQUEST, false, "Task status is required.", null);
            }
            TaskStatus newStatus = TaskStatus.fromValue(statusValue);
            Employee employee = employeeService.getAuthenticatedEmployee(authentication);
            Task updated = taskService.updateTaskStatus(id, newStatus, employee.getId());
            return buildResponse(HttpStatus.OK, true, "Task status updated successfully.", updated);
        } catch (NoSuchElementException ex) {
            return buildResponse(HttpStatus.NOT_FOUND, false, ex.getMessage(), null);
        } catch (IllegalArgumentException ex) {
            return buildResponse(HttpStatus.BAD_REQUEST, false, ex.getMessage(), null);
        } catch (IllegalStateException ex) {
            return buildResponse(HttpStatus.UNAUTHORIZED, false, ex.getMessage(), null);
        } catch (Exception ex) {
            logger.error("Error updating task status {}: {}", id, ex.getMessage());
            return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, false, "Unable to update task status.", null);
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete Task", description = "Deletes a task owned by the authenticated employee.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Task deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Task not found or access denied"),
            @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public ResponseEntity<Map<String, Object>> deleteTask(
            @Parameter(description = "Task ID") @PathVariable String id,
            Authentication authentication) {
        try {
            Employee employee = employeeService.getAuthenticatedEmployee(authentication);
            taskService.deleteTask(id, employee.getId());
            return buildResponse(HttpStatus.OK, true, "Task deleted successfully.", null);
        } catch (NoSuchElementException ex) {
            return buildResponse(HttpStatus.NOT_FOUND, false, ex.getMessage(), null);
        } catch (IllegalArgumentException ex) {
            return buildResponse(HttpStatus.BAD_REQUEST, false, ex.getMessage(), null);
        } catch (IllegalStateException ex) {
            return buildResponse(HttpStatus.UNAUTHORIZED, false, ex.getMessage(), null);
        } catch (Exception ex) {
            logger.error("Error deleting task {}: {}", id, ex.getMessage());
            return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, false, "Unable to delete task.", null);
        }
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
