package com.employee.tasktracker.repository;

import com.employee.tasktracker.enums.TaskStatus;
import com.employee.tasktracker.model.Task;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data MongoDB repository for employee-scoped task queries and counts.
 */
@Repository
public interface TaskRepository extends MongoRepository<Task, String> {

    /** Returns all tasks owned by an employee, newest first. */
    List<Task> findByEmployeeIdOrderByCreatedAtDesc(String employeeId);

    /** Returns tasks owned by an employee filtered by status, newest first. */
    List<Task> findByEmployeeIdAndStatusOrderByCreatedAtDesc(String employeeId, TaskStatus status);

    /** Fetches a task only if it belongs to the specified employee (ownership check). */
    Optional<Task> findByIdAndEmployeeId(String id, String employeeId);

    /** Counts all tasks belonging to an employee. */
    long countByEmployeeId(String employeeId);

    /** Counts tasks belonging to an employee for a given status. */
    long countByEmployeeIdAndStatus(String employeeId, TaskStatus status);
}
