package com.employee.tasktracker.repository;

import com.employee.tasktracker.model.Employee;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data MongoDB repository for employee account lookups and persistence.
 */
@Repository
public interface EmployeeRepository extends MongoRepository<Employee, String> {

    /** Finds an employee by email, ignoring uppercase/lowercase differences. */
    Optional<Employee> findByEmailIgnoreCase(String email);

    /** Checks whether an email address is already registered. */
    boolean existsByEmailIgnoreCase(String email);
}
