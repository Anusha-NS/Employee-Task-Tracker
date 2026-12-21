package com.employee.tasktracker.interfaces;

import com.employee.tasktracker.enums.TaskStatus;
import com.employee.tasktracker.model.Task;

import java.util.List;

public interface TaskInterface {

    Task createTask(Task task, String employeeId);

    List<Task> getTasksForEmployee(String employeeId, String statusFilter, String searchQuery);

    Task getTaskByIdForEmployee(String taskId, String employeeId);

    Task updateTask(String taskId, Task updatedData, String employeeId);

    Task updateTaskStatus(String taskId, TaskStatus status, String employeeId);

    void deleteTask(String taskId, String employeeId);
}
