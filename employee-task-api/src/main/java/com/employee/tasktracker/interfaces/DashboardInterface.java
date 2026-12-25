package com.employee.tasktracker.interfaces;

import java.util.Map;

/**
 * Business contract for dashboard task statistics.
 */
public interface DashboardInterface {

    /** Computes total, pending, in-progress, and completed task counts for an employee. */
    Map<String, Object> getSummary(String employeeId);
}
