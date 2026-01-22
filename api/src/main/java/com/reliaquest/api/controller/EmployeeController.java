package com.reliaquest.api.controller;

import com.reliaquest.api.service.EmployeeService;
import com.reliaquest.server.model.CreateMockEmployeeInput;
import com.reliaquest.server.model.MockEmployee;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for managing employee operations.
 * Provides endpoints for CRUD operations on employees.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/employee")
@RequiredArgsConstructor
public class EmployeeController implements IEmployeeController<MockEmployee, CreateMockEmployeeInput> {

    private final EmployeeService employeeService;

    /**
     * Retrieves all employees.
     * @return ResponseEntity containing the list of employees or no content status.
     */
    @Override
    @GetMapping()
    public ResponseEntity<List<MockEmployee>> getAllEmployees() {
        log.info("GET /api/v1/employee - Retrieving all employees");
        List<MockEmployee> employees = employeeService.getAllEmployees();
        return employees.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(employees);
    }

    /**
     * Searches for employees by name.
     * @param searchString the search string to filter employee names.
     */
    @Override
    @GetMapping("/search/{searchString}")
    public ResponseEntity<List<MockEmployee>> getEmployeesByNameSearch(@PathVariable String searchString) {
        log.info("GET /api/v1/employee/search/{} - Searching employees by searchString", searchString);
        List<MockEmployee> employees = employeeService.getEmployeesByNameSearch(searchString);
        if (employees.isEmpty()) {
            log.info("No employees found matching search string: {}", searchString);
        }
        return employees.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(employees);
    }

    /**
     * Retrieves an employee by ID.
     * @param id the ID of the employee to retrieve.
     */
    @Override
    @GetMapping("/{id}")
    public ResponseEntity<MockEmployee> getEmployeeById(@PathVariable String id) {
        log.info("GET /api/v1/employee/{} - Retrieving employee by ID", id);
        MockEmployee employee = employeeService.getEmployeeById(id);
        return ResponseEntity.ok(employee);
    }

    /**
     * Retrieves the highest salary among employees.
     * @return ResponseEntity containing the highest salary or no content status.
     */
    @Override
    @GetMapping("/highestSalary")
    public ResponseEntity<Integer> getHighestSalaryOfEmployees() {
        log.info("GET /api/v1/employee/highestSalary - Retrieving highest salary of employees");
        MockEmployee employee = employeeService.getHighestSalaryOfEmployees();
        return employee == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(employee.getSalary());
    }

    /**
     * Retrieves the names of the top ten highest earning employees.
     * @return ResponseEntity containing the list of names or no content status.
     */
    @Override
    @GetMapping("/topTenHighestEarningEmployeeNames")
    public ResponseEntity<List<String>> getTopTenHighestEarningEmployeeNames() {
        log.info(
                "GET /api/v1/employee/topTenHighestEarningEmployeeNames - Retrieving top ten highest earning employee names");
        List<MockEmployee> employees = employeeService.getTopTenHighestEarningEmployeeNames();
        List<String> employeeNames =
                employees.stream().map(MockEmployee::getName).toList();
        return employeeNames.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(employeeNames);
    }

    /**
     * Creates a new employee.
     * @param employeeInput the input data for creating the employee.
     * @return ResponseEntity containing the created employee.
     */
    @Override
    @PostMapping()
    public ResponseEntity<MockEmployee> createEmployee(@Valid @RequestBody CreateMockEmployeeInput employeeInput) {
        log.info("POST /api/v1/employee - Creating new employee: {}", employeeInput);
        MockEmployee createdEmployee = employeeService.createEmployee(employeeInput);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdEmployee);
    }

    /**
     * Deletes an employee by ID.
     * @param id the ID of the employee to delete.
     * @return ResponseEntity containing the deletion result message.
     */
    @Override
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteEmployeeById(@PathVariable String id) {
        log.info("DELETE /api/v1/employee/{} - Deleting employee by ID", id);
        String result = employeeService.deleteEmployeeById(id);
        return ResponseEntity.ok(result);
    }
}
