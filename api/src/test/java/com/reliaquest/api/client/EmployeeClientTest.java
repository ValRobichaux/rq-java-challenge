package com.reliaquest.api.client;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.reliaquest.server.model.CreateMockEmployeeInput;
import com.reliaquest.server.model.MockEmployee;
import com.reliaquest.server.model.Response;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@ExtendWith(MockitoExtension.class)
class EmployeeClientTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private EmployeeClient employeeClient;

    private final String baseUrl = "http://localhost:8112";

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(employeeClient, "employeeApiUrl", baseUrl);
    }

    @Test
    void getAllEmployees_ShouldReturnListOfEmployees() {
        MockEmployee[] employees = {
            createMockEmployee("1", "John Doe", 100000, 30), createMockEmployee("2", "Jane Smith", 120000, 28)
        };
        Response<MockEmployee[]> response = Response.handledWith(employees);
        ResponseEntity<Response<MockEmployee[]>> responseEntity = ResponseEntity.ok(response);

        when(restTemplate.exchange(
                        eq(baseUrl + "/api/v1/employee"),
                        eq(HttpMethod.GET),
                        isNull(),
                        any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        List<MockEmployee> result = employeeClient.getAllEmployees();

        assertEquals(2, result.size());
        assertEquals("John Doe", result.get(0).getName());
        assertEquals("Jane Smith", result.get(1).getName());
    }

    @Test
    void getAllEmployees_WhenResponseBodyIsNull_ShouldReturnEmptyList() {
        ResponseEntity<Response<MockEmployee[]>> responseEntity = ResponseEntity.ok(null);

        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        List<MockEmployee> result = employeeClient.getAllEmployees();

        assertTrue(result.isEmpty());
    }

    @Test
    void getAllEmployees_WhenDataIsNull_ShouldReturnEmptyList() {
        Response<MockEmployee[]> response = Response.handledWith(null);
        ResponseEntity<Response<MockEmployee[]>> responseEntity = ResponseEntity.ok(response);

        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        List<MockEmployee> result = employeeClient.getAllEmployees();

        assertTrue(result.isEmpty());
    }

    @Test
    void createEmployee_ShouldReturnCreatedEmployee() {
        CreateMockEmployeeInput input = new CreateMockEmployeeInput();
        input.setName("New Employee");
        input.setSalary(80000);
        input.setAge(25);
        input.setTitle("Developer");

        MockEmployee createdEmployee = createMockEmployee("3", "New Employee", 80000, 25);
        Response<MockEmployee> response = Response.handledWith(createdEmployee);
        ResponseEntity<Response<MockEmployee>> responseEntity = ResponseEntity.ok(response);

        when(restTemplate.exchange(
                        eq(baseUrl + "/api/v1/employee"),
                        eq(HttpMethod.POST),
                        any(),
                        any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        MockEmployee result = employeeClient.createEmployee(input);

        assertNotNull(result);
        assertEquals("New Employee", result.getName());
        assertEquals(80000, result.getSalary());
    }

    @Test
    void createEmployee_WhenResponseBodyIsNull_ShouldReturnNull() {
        CreateMockEmployeeInput input = new CreateMockEmployeeInput();
        input.setName("New Employee");
        input.setSalary(80000);
        input.setAge(25);
        input.setTitle("Developer");

        ResponseEntity<Response<MockEmployee>> responseEntity = ResponseEntity.ok(null);

        when(restTemplate.exchange(anyString(), eq(HttpMethod.POST), any(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        MockEmployee result = employeeClient.createEmployee(input);

        assertNull(result);
    }

    @Test
    void deleteEmployee_ShouldReturnTrue() {
        Response<Boolean> response = Response.handledWith(true);
        ResponseEntity<Response<Boolean>> responseEntity = ResponseEntity.ok(response);

        when(restTemplate.exchange(
                        eq(baseUrl + "/api/v1/employee"),
                        eq(HttpMethod.DELETE),
                        any(),
                        any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        boolean result = employeeClient.deleteEmployee("John Doe");

        assertTrue(result);
    }

    @Test
    void deleteEmployee_WhenResponseBodyIsNull_ShouldReturnFalse() {
        ResponseEntity<Response<Boolean>> responseEntity = ResponseEntity.ok(null);

        when(restTemplate.exchange(anyString(), eq(HttpMethod.DELETE), any(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        boolean result = employeeClient.deleteEmployee("John Doe");

        assertFalse(result);
    }

    @Test
    void deleteEmployee_WhenDataIsNull_ShouldReturnFalse() {
        Response<Boolean> response = Response.handledWith(null);
        ResponseEntity<Response<Boolean>> responseEntity = ResponseEntity.ok(response);

        when(restTemplate.exchange(anyString(), eq(HttpMethod.DELETE), any(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        boolean result = employeeClient.deleteEmployee("John Doe");

        assertFalse(result);
    }

    @Test
    void recover_ShouldReturnEmptyList() {
        RestClientException exception = new RestClientException("Connection failed");

        List<MockEmployee> result = employeeClient.recover(exception);

        assertTrue(result.isEmpty());
    }

    @Test
    void recoverCreateEmployee_ShouldThrowRuntimeException() {
        RestClientException exception = new RestClientException("Connection failed");
        CreateMockEmployeeInput input = new CreateMockEmployeeInput();
        input.setName("Test");
        input.setSalary(50000);
        input.setAge(25);
        input.setTitle("Dev");

        assertThrows(RuntimeException.class, () -> employeeClient.recoverCreateEmployee(exception, input));
    }

    @Test
    void recoverDeleteEmployee_ShouldThrowRuntimeException() {
        RestClientException exception = new RestClientException("Connection failed");

        assertThrows(RuntimeException.class, () -> employeeClient.recoverDeleteEmployee(exception, "Test Name"));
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
