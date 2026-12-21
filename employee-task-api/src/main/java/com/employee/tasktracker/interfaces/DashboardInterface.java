package com.employee.tasktracker.interfaces;

import com.employee.tasktracker.model.Task;

import java.util.List;
import java.util.Map;

public interface DashboardInterface {

    Map<String, Object> getSummary(String employeeId);

    List<Task> getRecentTasks(String employeeId);
}
