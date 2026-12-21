package com.employee.tasktracker.implementation;

import com.employee.tasktracker.enums.TaskStatus;
import com.employee.tasktracker.interfaces.DashboardInterface;
import com.employee.tasktracker.model.Task;
import com.employee.tasktracker.repository.TaskRepository;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class DashboardImplementation implements DashboardInterface {

    private final TaskRepository taskRepository;

    public DashboardImplementation(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public Map<String, Object> getSummary(String employeeId) {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalTasks", taskRepository.countByEmployeeId(employeeId));
        summary.put("pendingTasks", taskRepository.countByEmployeeIdAndStatus(employeeId, TaskStatus.PENDING));
        summary.put("inProgressTasks", taskRepository.countByEmployeeIdAndStatus(employeeId, TaskStatus.IN_PROGRESS));
        summary.put("completedTasks", taskRepository.countByEmployeeIdAndStatus(employeeId, TaskStatus.COMPLETED));
        return summary;
    }

    @Override
    public List<Task> getRecentTasks(String employeeId) {
        return taskRepository.findTop5ByEmployeeIdOrderByCreatedAtDesc(employeeId);
    }
}
