package com.employee.tasktracker.repository;

import com.employee.tasktracker.enums.TaskStatus;
import com.employee.tasktracker.model.Task;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends MongoRepository<Task, String> {

    List<Task> findByEmployeeIdOrderByCreatedAtDesc(String employeeId);

    List<Task> findByEmployeeIdAndStatusOrderByCreatedAtDesc(String employeeId, TaskStatus status);

    List<Task> findTop5ByEmployeeIdOrderByCreatedAtDesc(String employeeId);

    Optional<Task> findByIdAndEmployeeId(String id, String employeeId);

    long countByEmployeeId(String employeeId);

    long countByEmployeeIdAndStatus(String employeeId, TaskStatus status);
}
