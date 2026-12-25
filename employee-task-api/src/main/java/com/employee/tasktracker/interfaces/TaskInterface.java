package com.employee.tasktracker.interfaces;

import com.employee.tasktracker.enums.TaskStatus;
import com.employee.tasktracker.model.Task;

import java.util.List;

/**
 * Business contract for creating, listing, updating, and deleting employee-owned tasks.
 */
public interface TaskInterface {

    /** Creates a new task owned by the specified employee. */
    Task createTask(Task task, String employeeId);

    /** Lists an employee's tasks with optional status filter and keyword search. */
    List<Task> getTasksForEmployee(String employeeId, String statusFilter, String searchQuery);

    /** Fetches a single task only if it belongs to the specified employee. */
    Task getTaskByIdForEmployee(String taskId, String employeeId);

    /** Updates editable fields of an employee-owned task. */
    Task updateTask(String taskId, Task updatedData, String employeeId);

    /** Updates only the status of an employee-owned task. */
    Task updateTaskStatus(String taskId, TaskStatus status, String employeeId);

    /** Deletes a task after confirming ownership. */
    void deleteTask(String taskId, String employeeId);
}
