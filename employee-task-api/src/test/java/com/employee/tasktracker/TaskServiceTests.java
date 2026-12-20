package com.employee.tasktracker;

import com.employee.tasktracker.enums.TaskStatus;
import com.employee.tasktracker.model.Task;
import com.employee.tasktracker.repository.TaskRepository;
import com.employee.tasktracker.service.TaskService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTests {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    void createTask_assignsAuthenticatedEmployeeAndDefaultStatus() {
        Task input = new Task();
        input.setTitle("Prepare Weekly Report");
        input.setDescription("Summarize sprint progress");
        input.setDueDate(LocalDate.now().plusDays(3));
        input.setEmployeeId("untrusted-id");

        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> {
            Task saved = invocation.getArgument(0);
            saved.setId("task-123");
            return saved;
        });

        Task result = taskService.createTask(input, "emp-001");

        assertEquals("task-123", result.getId());
        assertEquals("emp-001", result.getEmployeeId());
        assertEquals(TaskStatus.PENDING, result.getStatus());
        assertEquals("Prepare Weekly Report", result.getTitle());
        assertNotNull(result.getCreatedAt());
        assertNotNull(result.getUpdatedAt());
    }

    @Test
    void createTask_missingTitleThrowsException() {
        Task input = new Task();
        input.setDueDate(LocalDate.now().plusDays(1));

        assertThrows(IllegalArgumentException.class, () -> taskService.createTask(input, "emp-001"));
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void getTaskById_enforcesOwnership() {
        when(taskRepository.findByIdAndEmployeeId("task-999", "emp-002")).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> taskService.getTaskByIdForEmployee("task-999", "emp-002"));
    }

    @Test
    void updateTaskStatus_updatesExistingOwnedTask() {
        Task existing = new Task();
        existing.setId("task-1");
        existing.setEmployeeId("emp-001");
        existing.setTitle("Test Task");
        existing.setStatus(TaskStatus.PENDING);

        when(taskRepository.findByIdAndEmployeeId("task-1", "emp-001")).thenReturn(Optional.of(existing));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Task updated = taskService.updateTaskStatus("task-1", TaskStatus.COMPLETED, "emp-001");

        assertEquals(TaskStatus.COMPLETED, updated.getStatus());
        assertNotNull(updated.getUpdatedAt());
    }
}
