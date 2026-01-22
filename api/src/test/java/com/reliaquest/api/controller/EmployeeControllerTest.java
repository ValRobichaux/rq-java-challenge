package com.reliaquest.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.service.EmployeeService;
import com.reliaquest.server.model.CreateMockEmployeeInput;
import com.reliaquest.server.model.MockEmployee;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;

    @Test
    void getAllEmployees_ShouldReturnListOfEmployees() throws Exception {
        List<MockEmployee> employees = Arrays.asList(
                createMockEmployee("1", "John Doe", 100000, 30), createMockEmployee("2", "Jane Smith", 120000, 28));

        when(employeeService.getAllEmployees()).thenReturn(employees);

        mockMvc.perform(get("/api/v1/employee"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].employee_name").value("John Doe"))
                .andExpect(jsonPath("$[1].employee_name").value("Jane Smith"))
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getAllEmployees_WhenEmpty_ShouldReturnNoContent() throws Exception {
        when(employeeService.getAllEmployees()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/employee")).andExpect(status().isNoContent());
    }

    @Test
    void getEmployeesByNameSearch_ShouldReturnMatchingEmployees() throws Exception {
        List<MockEmployee> employees = Arrays.asList(createMockEmployee("1", "John Doe", 100000, 30));

        when(employeeService.getEmployeesByNameSearch("John")).thenReturn(employees);

        mockMvc.perform(get("/api/v1/employee/search/John"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].employee_name").value("John Doe"))
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void getEmployeesByNameSearch_WhenNoMatch_ShouldReturnNoContent() throws Exception {
        when(employeeService.getEmployeesByNameSearch("Unknown")).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/employee/search/Unknown")).andExpect(status().isNoContent());
    }

    @Test
    void getEmployeeById_ShouldReturnEmployee() throws Exception {
        MockEmployee employee = createMockEmployee("123", "John Doe", 100000, 30);

        when(employeeService.getEmployeeById("123")).thenReturn(employee);

        mockMvc.perform(get("/api/v1/employee/123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employee_name").value("John Doe"))
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    void getEmployeeById_WhenNotFound_ShouldReturn404() throws Exception {
        when(employeeService.getEmployeeById("999"))
                .thenThrow(new EmployeeNotFoundException("Employee with ID 999 not found"));

        mockMvc.perform(get("/api/v1/employee/999")).andExpect(status().isNotFound());
    }

    @Test
    void getHighestSalaryOfEmployees_ShouldReturnHighestSalary() throws Exception {
        MockEmployee employee = createMockEmployee("1", "High Earner", 500000, 40);

        when(employeeService.getHighestSalaryOfEmployees()).thenReturn(employee);

        mockMvc.perform(get("/api/v1/employee/highestSalary"))
                .andExpect(status().isOk())
                .andExpect(content().string("500000"));
    }

    @Test
    void getHighestSalaryOfEmployees_WhenNoEmployees_ShouldReturnNoContent() throws Exception {
        when(employeeService.getHighestSalaryOfEmployees()).thenReturn(null);

        mockMvc.perform(get("/api/v1/employee/highestSalary")).andExpect(status().isNoContent());
    }

    @Test
    void getTopTenHighestEarningEmployeeNames_ShouldReturnListOfNames() throws Exception {
        List<MockEmployee> employees = Arrays.asList(
                createMockEmployee("1", "Top Earner 1", 500000, 40),
                createMockEmployee("2", "Top Earner 2", 450000, 35));

        when(employeeService.getTopTenHighestEarningEmployeeNames()).thenReturn(employees);

        mockMvc.perform(get("/api/v1/employee/topTenHighestEarningEmployeeNames"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("Top Earner 1"))
                .andExpect(jsonPath("$[1]").value("Top Earner 2"))
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void createEmployee_ShouldReturnCreatedEmployee() throws Exception {
        MockEmployee createdEmployee = createMockEmployee("123", "New Employee", 80000, 25);

        when(employeeService.createEmployee(any(CreateMockEmployeeInput.class))).thenReturn(createdEmployee);

        String requestBody =
                """
                {
                    "name": "New Employee",
                    "salary": 80000,
                    "age": 25,
                    "title": "Developer",
                    "email": "new@test.com"
                }
                """;

        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.employee_name").value("New Employee"))
                .andExpect(jsonPath("$.employee_salary").value(80000));
    }

    @Test
    void createEmployee_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        String requestBody =
                """
                {
                    "name": "",
                    "salary": -1000,
                    "age": 10,
                    "title": ""
                }
                """;

        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteEmployeeById_ShouldReturnEmployeeName() throws Exception {
        when(employeeService.deleteEmployeeById("123")).thenReturn("John Doe");

        mockMvc.perform(delete("/api/v1/employee/123"))
                .andExpect(status().isOk())
                .andExpect(content().string("John Doe"));
    }

    @Test
    void deleteEmployeeById_WhenNotFound_ShouldReturn404() throws Exception {
        when(employeeService.deleteEmployeeById("999"))
                .thenThrow(new EmployeeNotFoundException("Employee with ID 999 not found"));

        mockMvc.perform(delete("/api/v1/employee/999")).andExpect(status().isNotFound());
    }

    private MockEmployee createMockEmployee(String id, String name, int salary, int age) {
        // Create a proper UUID from the id string
        UUID uuid;
        try {
            // Try parsing as UUID first
            uuid = UUID.fromString(id);
        } catch (IllegalArgumentException e) {
            // If not a valid UUID, create one by padding
            String paddedId = String.format(
                    "%s%s", id, "00000000-0000-0000-0000-000000000000".substring(Math.min(id.length(), 35)));
            // Ensure it's exactly 36 characters
            if (paddedId.length() > 36) {
                paddedId = paddedId.substring(0, 36);
            }
            uuid = UUID.fromString(paddedId);
        }

        return MockEmployee.builder()
                .id(uuid)
                .name(name)
                .salary(salary)
                .age(age)
                .title("Test Title")
                .email("test@example.com")
                .build();
    }
}
