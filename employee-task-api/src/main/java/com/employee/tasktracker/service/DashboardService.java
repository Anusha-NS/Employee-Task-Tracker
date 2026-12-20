package com.employee.tasktracker.service;

import com.employee.tasktracker.enums.TaskStatus;
import com.employee.tasktracker.model.Task;
import com.employee.tasktracker.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final TaskRepository taskRepository;

    public DashboardService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public Map<String, Object> getSummary(String employeeId) {
        long totalTasks = taskRepository.countByEmployeeId(employeeId);
        long pendingTasks = taskRepository.countByEmployeeIdAndStatus(employeeId, TaskStatus.PENDING);
        long inProgressTasks = taskRepository.countByEmployeeIdAndStatus(employeeId, TaskStatus.IN_PROGRESS);
        long completedTasks = taskRepository.countByEmployeeIdAndStatus(employeeId, TaskStatus.COMPLETED);

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalTasks", totalTasks);
        summary.put("pendingTasks", pendingTasks);
        summary.put("inProgressTasks", inProgressTasks);
        summary.put("completedTasks", completedTasks);
        return summary;
    }

    public List<Task> getRecentTasks(String employeeId) {
        return taskRepository.findTop5ByEmployeeIdOrderByCreatedAtDesc(employeeId);
    }
}
