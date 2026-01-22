package com.reliaquest.api.service;

import com.reliaquest.api.client.EmployeeClient;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.server.model.CreateMockEmployeeInput;
import com.reliaquest.server.model.MockEmployee;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * Service layer for employee business logic.
 * Handles caching, validation, and orchestrates calls to the EmployeeClient.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeClient employeeClient;

    @Cacheable(value = "employees", unless = "#result.isEmpty()")
    public List<MockEmployee> getAllEmployees() {
        log.debug("Fetching all employees via EmployeeClient");
        return employeeClient.getAllEmployees();
    }

    public List<MockEmployee> getEmployeesByNameSearch(String searchString) {
        if (searchString == null || searchString.trim().isEmpty()) {
            log.debug("Search string is empty or null, returning all employees");
            return getAllEmployees();
        }
        log.debug("Fetching employees by name search via EmployeeClient: {}", searchString);
        return employeeClient.getAllEmployees().stream()
                .filter(emp ->
                        emp.getName() != null && emp.getName().toLowerCase().contains(searchString.toLowerCase()))
                .toList();
    }

    public MockEmployee getEmployeeById(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Employee ID cannot be null or blank");
        }
        log.debug("Fetching employee by ID via EmployeeClient: {}", id);
        MockEmployee employee = employeeClient.getEmployeeById(id);
        if (employee == null) {
            throw new EmployeeNotFoundException("Employee with ID " + id + " not found");
        }
        return employee;
    }

    public MockEmployee getHighestSalaryOfEmployees() {
        log.debug("Fetching employee with highest salary via EmployeeClient");
        return getAllEmployees().stream()
                .max((e1, e2) -> Integer.compare(e1.getSalary(), e2.getSalary()))
                .orElse(null);
    }

    public List<MockEmployee> getTopTenHighestEarningEmployeeNames() {
        log.debug("Fetching top ten highest earning employees via EmployeeClient");
        return getAllEmployees().stream()
                .sorted((e1, e2) -> Integer.compare(e2.getSalary(), e1.getSalary()))
                .limit(10)
                .toList();
    }

    @CacheEvict(value = "employees", allEntries = true)
    public MockEmployee createEmployee(CreateMockEmployeeInput employeeInput) {
        log.debug("Creating new employee via EmployeeClient: {}", employeeInput);
        MockEmployee createdEmployee = employeeClient.createEmployee(employeeInput);
        if (createdEmployee == null) {
            throw new RuntimeException("Failed to create employee - API returned null");
        }
        return createdEmployee;
    }

    @CacheEvict(value = "employees", allEntries = true)
    public String deleteEmployeeById(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Employee ID cannot be null or blank");
        }

        // Fetch employee to verify existence and get name for deletion
        MockEmployee employee = getEmployeeById(id);

        // Delete by name as per API requirement -> Handling Mismatch between server module and API contract
        boolean deleted = employeeClient.deleteEmployee(employee.getName());

        if (!deleted) {
            throw new RuntimeException("Failed to delete employee with ID " + id);
        }

        return employee.getName();
    }
}
