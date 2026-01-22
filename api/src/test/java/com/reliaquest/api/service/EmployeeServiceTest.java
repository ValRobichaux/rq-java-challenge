package com.reliaquest.api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.reliaquest.api.client.EmployeeClient;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.server.model.CreateMockEmployeeInput;
import com.reliaquest.server.model.MockEmployee;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeClient employeeClient;

    @InjectMocks
    private EmployeeService employeeService;

    private List<MockEmployee> mockEmployees;

    @BeforeEach
    void setUp() {
        mockEmployees = Arrays.asList(
                createMockEmployee("1", "John Doe", 100000, 30),
                createMockEmployee("2", "Jane Smith", 120000, 28),
                createMockEmployee("3", "Bob Johnson", 90000, 35),
                createMockEmployee("4", "Alice Williams", 150000, 32));
    }

    @Test
    void getAllEmployees_ShouldReturnAllEmployees() {
        when(employeeClient.getAllEmployees()).thenReturn(mockEmployees);

        List<MockEmployee> result = employeeService.getAllEmployees();

        assertEquals(4, result.size());
        verify(employeeClient, times(1)).getAllEmployees();
    }

    @Test
    void getEmployeesByNameSearch_WithValidSearch_ShouldReturnMatchingEmployees() {
        when(employeeClient.getAllEmployees()).thenReturn(mockEmployees);

        List<MockEmployee> result = employeeService.getEmployeesByNameSearch("John");

        assertEquals(2, result.size()); // John Doe and Bob Johnson
        assertTrue(result.stream().anyMatch(e -> e.getName().equals("John Doe")));
        assertTrue(result.stream().anyMatch(e -> e.getName().equals("Bob Johnson")));
    }

    @Test
    void getEmployeesByNameSearch_WithEmptySearch_ShouldReturnAllEmployees() {
        when(employeeClient.getAllEmployees()).thenReturn(mockEmployees);

        List<MockEmployee> result = employeeService.getEmployeesByNameSearch("");

        assertEquals(4, result.size());
    }

    @Test
    void getEmployeesByNameSearch_WithNullSearch_ShouldReturnAllEmployees() {
        when(employeeClient.getAllEmployees()).thenReturn(mockEmployees);

        List<MockEmployee> result = employeeService.getEmployeesByNameSearch(null);

        assertEquals(4, result.size());
    }

    @Test
    void getEmployeesByNameSearch_CaseInsensitive_ShouldReturnMatch() {
        when(employeeClient.getAllEmployees()).thenReturn(mockEmployees);

        List<MockEmployee> result = employeeService.getEmployeesByNameSearch("JANE");

        assertEquals(1, result.size());
        assertEquals("Jane Smith", result.get(0).getName());
    }

    @Test
    void getEmployeeById_WithValidId_ShouldReturnEmployee() {
        String employeeId = mockEmployees.get(0).getId().toString();
        when(employeeClient.getEmployeeById(employeeId)).thenReturn(mockEmployees.get(0));

        MockEmployee result = employeeService.getEmployeeById(employeeId);

        assertNotNull(result);
        assertEquals("John Doe", result.getName());
    }

    @Test
    void getEmployeeById_WithInvalidId_ShouldThrowException() {
        when(employeeClient.getEmployeeById("999")).thenReturn(null);

        assertThrows(EmployeeNotFoundException.class, () -> employeeService.getEmployeeById("999"));
    }

    @Test
    void getEmployeeById_WithNullId_ShouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> employeeService.getEmployeeById(null));
    }

    @Test
    void getEmployeeById_WithBlankId_ShouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> employeeService.getEmployeeById("  "));
    }

    @Test
    void getHighestSalaryOfEmployees_ShouldReturnEmployeeWithHighestSalary() {
        when(employeeClient.getAllEmployees()).thenReturn(mockEmployees);

        MockEmployee result = employeeService.getHighestSalaryOfEmployees();

        assertNotNull(result);
        assertEquals("Alice Williams", result.getName());
        assertEquals(150000, result.getSalary());
    }

    @Test
    void getHighestSalaryOfEmployees_WithNoEmployees_ShouldReturnNull() {
        when(employeeClient.getAllEmployees()).thenReturn(List.of());

        MockEmployee result = employeeService.getHighestSalaryOfEmployees();

        assertNull(result);
    }

    @Test
    void getTopTenHighestEarningEmployeeNames_ShouldReturnSortedList() {
        when(employeeClient.getAllEmployees()).thenReturn(mockEmployees);

        List<MockEmployee> result = employeeService.getTopTenHighestEarningEmployeeNames();

        assertEquals(4, result.size());
        assertEquals("Alice Williams", result.get(0).getName());
        assertEquals("Jane Smith", result.get(1).getName());
        assertEquals("John Doe", result.get(2).getName());
        assertEquals("Bob Johnson", result.get(3).getName());
    }

    @Test
    void getTopTenHighestEarningEmployeeNames_WithMoreThan10_ShouldReturnOnly10() {
        List<MockEmployee> manyEmployees = Arrays.asList(
                createMockEmployee("1", "E1", 100000, 30),
                createMockEmployee("2", "E2", 200000, 30),
                createMockEmployee("3", "E3", 300000, 30),
                createMockEmployee("4", "E4", 400000, 30),
                createMockEmployee("5", "E5", 500000, 30),
                createMockEmployee("6", "E6", 600000, 30),
                createMockEmployee("7", "E7", 700000, 30),
                createMockEmployee("8", "E8", 800000, 30),
                createMockEmployee("9", "E9", 900000, 30),
                createMockEmployee("10", "E10", 1000000, 30),
                createMockEmployee("11", "E11", 1100000, 30),
                createMockEmployee("12", "E12", 1200000, 30));

        when(employeeClient.getAllEmployees()).thenReturn(manyEmployees);

        List<MockEmployee> result = employeeService.getTopTenHighestEarningEmployeeNames();

        assertEquals(10, result.size());
        assertEquals("E12", result.get(0).getName());
    }

    @Test
    void createEmployee_WithValidInput_ShouldReturnCreatedEmployee() {
        CreateMockEmployeeInput input = new CreateMockEmployeeInput();
        input.setName("New Employee");
        input.setSalary(80000);
        input.setAge(25);
        input.setTitle("Developer");

        MockEmployee createdEmployee = createMockEmployee("5", "New Employee", 80000, 25);

        when(employeeClient.createEmployee(input)).thenReturn(createdEmployee);

        MockEmployee result = employeeService.createEmployee(input);

        assertNotNull(result);
        assertEquals("New Employee", result.getName());
        verify(employeeClient, times(1)).createEmployee(input);
    }

    @Test
    void createEmployee_WhenClientReturnsNull_ShouldThrowException() {
        CreateMockEmployeeInput input = new CreateMockEmployeeInput();
        input.setName("New Employee");
        input.setSalary(80000);
        input.setAge(25);
        input.setTitle("Developer");

        when(employeeClient.createEmployee(input)).thenReturn(null);

        assertThrows(RuntimeException.class, () -> employeeService.createEmployee(input));
    }

    @Test
    void deleteEmployeeById_WithValidId_ShouldReturnEmployeeName() {
        String employeeId = mockEmployees.get(0).getId().toString();
        when(employeeClient.getEmployeeById(employeeId)).thenReturn(mockEmployees.get(0));
        when(employeeClient.deleteEmployee("John Doe")).thenReturn(true);

        String result = employeeService.deleteEmployeeById(employeeId);

        assertEquals("John Doe", result);
        verify(employeeClient, times(1)).deleteEmployee("John Doe");
    }

    @Test
    void deleteEmployeeById_WhenEmployeeNotFound_ShouldThrowException() {
        when(employeeClient.getEmployeeById("999")).thenReturn(null);

        assertThrows(EmployeeNotFoundException.class, () -> employeeService.deleteEmployeeById("999"));
    }

    @Test
    void deleteEmployeeById_WhenDeletionFails_ShouldThrowException() {
        String employeeId = mockEmployees.get(0).getId().toString();
        when(employeeClient.getEmployeeById(employeeId)).thenReturn(mockEmployees.get(0));
        when(employeeClient.deleteEmployee("John Doe")).thenReturn(false);

        assertThrows(RuntimeException.class, () -> employeeService.deleteEmployeeById(employeeId));
    }

    @Test
    void deleteEmployeeById_WithNullId_ShouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> employeeService.deleteEmployeeById(null));
    }

    @Test
    void deleteEmployeeById_WithBlankId_ShouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> employeeService.deleteEmployeeById("   "));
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
