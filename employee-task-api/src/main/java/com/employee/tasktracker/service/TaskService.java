package com.employee.tasktracker.service;

import com.employee.tasktracker.enums.TaskStatus;
import com.employee.tasktracker.model.Task;
import com.employee.tasktracker.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public Task createTask(Task task, String employeeId) {
        validateTaskInput(task);

        Task newTask = new Task();
        newTask.setEmployeeId(employeeId);
        newTask.setTitle(task.getTitle().trim());
        newTask.setDescription(task.getDescription() != null ? task.getDescription().trim() : "");
        newTask.setStatus(task.getStatus() != null ? task.getStatus() : TaskStatus.PENDING);
        newTask.setDueDate(task.getDueDate());

        LocalDateTime now = LocalDateTime.now();
        newTask.setCreatedAt(now);
        newTask.setUpdatedAt(now);

        return taskRepository.save(newTask);
    }

    public List<Task> getTasksForEmployee(String employeeId, String statusFilter, String searchQuery) {
        List<Task> tasks;

        if (statusFilter != null && !statusFilter.isBlank() && !"ALL".equalsIgnoreCase(statusFilter.trim())) {
            TaskStatus status = TaskStatus.fromValue(statusFilter);
            tasks = taskRepository.findByEmployeeIdAndStatusOrderByCreatedAtDesc(employeeId, status);
        } else {
            tasks = taskRepository.findByEmployeeIdOrderByCreatedAtDesc(employeeId);
        }

        if (searchQuery != null && !searchQuery.isBlank()) {
            String query = searchQuery.trim().toLowerCase();
            tasks = tasks.stream()
                    .filter(task -> {
                        boolean titleMatch = task.getTitle() != null && task.getTitle().toLowerCase().contains(query);
                        boolean descMatch = task.getDescription() != null && task.getDescription().toLowerCase().contains(query);
                        boolean idMatch = task.getId() != null && task.getId().toLowerCase().contains(query);
                        return titleMatch || descMatch || idMatch;
                    })
                    .toList();
        }

        return tasks;
    }

    public Task getTaskByIdForEmployee(String taskId, String employeeId) {
        if (taskId == null || taskId.isBlank()) {
            throw new IllegalArgumentException("Task ID is required.");
        }
        return taskRepository.findByIdAndEmployeeId(taskId.trim(), employeeId)
                .orElseThrow(() -> new NoSuchElementException("Task not found or access denied."));
    }

    public Task updateTask(String taskId, Task updatedData, String employeeId) {
        validateTaskInput(updatedData);

        Task existing = getTaskByIdForEmployee(taskId, employeeId);
        existing.setTitle(updatedData.getTitle().trim());
        existing.setDescription(updatedData.getDescription() != null ? updatedData.getDescription().trim() : "");
        existing.setStatus(updatedData.getStatus() != null ? updatedData.getStatus() : existing.getStatus());
        existing.setDueDate(updatedData.getDueDate());
        existing.setUpdatedAt(LocalDateTime.now());

        return taskRepository.save(existing);
    }

    public Task updateTaskStatus(String taskId, TaskStatus status, String employeeId) {
        if (status == null) {
            throw new IllegalArgumentException("Task status is required.");
        }
        Task existing = getTaskByIdForEmployee(taskId, employeeId);
        existing.setStatus(status);
        existing.setUpdatedAt(LocalDateTime.now());
        return taskRepository.save(existing);
    }

    public void deleteTask(String taskId, String employeeId) {
        Task existing = getTaskByIdForEmployee(taskId, employeeId);
        taskRepository.delete(existing);
    }

    private void validateTaskInput(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("Task details are required.");
        }
        if (task.getTitle() == null || task.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Task title is required.");
        }
        if (task.getTitle().trim().length() > 150) {
            throw new IllegalArgumentException("Task title must not exceed 150 characters.");
        }
        if (task.getDescription() != null && task.getDescription().length() > 1000) {
            throw new IllegalArgumentException("Description must not exceed 1000 characters.");
        }
        if (task.getDueDate() == null) {
            throw new IllegalArgumentException("Due date is required.");
        }
    }
}
