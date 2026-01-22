package com.reliaquest.api.client;

import com.reliaquest.server.model.CreateMockEmployeeInput;
import com.reliaquest.server.model.DeleteMockEmployeeInput;
import com.reliaquest.server.model.MockEmployee;
import com.reliaquest.server.model.Response;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/**
 * HTTP client for interacting with the mock employee API.
 * Implements retry logic with exponential backoff for resilience.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EmployeeClient {

    private final RestTemplate restTemplate;

    @Value("${employee.api.url:http://localhost:8112}")
    private String employeeApiUrl;

    @Retryable(
            retryFor = {RestClientException.class},
            maxAttempts = 5,
            backoff = @Backoff(delay = 2000, multiplier = 2))
    public List<MockEmployee> getAllEmployees() {
        String url = employeeApiUrl + "/api/v1/employee";

        log.debug("Fetching all employees from URL: {}", url);

        var response = restTemplate.exchange(
                url,
                Objects.requireNonNull(HttpMethod.GET),
                null,
                new ParameterizedTypeReference<Response<MockEmployee[]>>() {});

        Response<MockEmployee[]> body = response.getBody();
        if (body != null && body.data() != null) {
            return Arrays.asList(body.data());
        }
        return List.of();
    }

    @Retryable(
            retryFor = {RestClientException.class},
            maxAttempts = 5,
            backoff = @Backoff(delay = 2000, multiplier = 2))
    public MockEmployee createEmployee(CreateMockEmployeeInput input) {
        String url = employeeApiUrl + "/api/v1/employee";

        log.debug("Creating new employee at URL: {}", url);

        var response = restTemplate.exchange(
                url,
                Objects.requireNonNull(HttpMethod.POST),
                new org.springframework.http.HttpEntity<>(Objects.requireNonNull(input)),
                new ParameterizedTypeReference<Response<MockEmployee>>() {});

        Response<MockEmployee> body = response.getBody();
        if (body != null && body.data() != null) {
            return body.data();
        }
        return null;
    }

    @Retryable(
            retryFor = {RestClientException.class},
            maxAttempts = 5,
            backoff = @Backoff(delay = 2000, multiplier = 2))
    public MockEmployee getEmployeeById(String id) {
        String url = employeeApiUrl + "/api/v1/employee/" + Objects.requireNonNull(id);

        log.debug("Fetching employee by ID from URL: {}", url);

        var response = restTemplate.exchange(
                url,
                Objects.requireNonNull(HttpMethod.GET),
                null,
                new ParameterizedTypeReference<Response<MockEmployee>>() {});

        Response<MockEmployee> body = response.getBody();
        if (body != null) {
            return body.data();
        }
        return null;
    }

    @Retryable(
            retryFor = {RestClientException.class},
            maxAttempts = 5,
            backoff = @Backoff(delay = 2000, multiplier = 2))

    public boolean deleteEmployee(String name) {
        String url = employeeApiUrl + "/api/v1/employee";

        log.debug("Deleting employee with name: {}", name);

        DeleteMockEmployeeInput input = new DeleteMockEmployeeInput();
        input.setName(Objects.requireNonNull(name));

        var response = restTemplate.exchange(
                url,
                Objects.requireNonNull(HttpMethod.DELETE),
                new org.springframework.http.HttpEntity<>(input),
                new ParameterizedTypeReference<Response<Boolean>>() {});

        Response<Boolean> body = response.getBody();
        return body != null && body.data() != null && body.data();
    }

    @Recover
    public List<MockEmployee> recover(RestClientException e) {
        log.error("Failed to fetch employees after retries: {}", e.getMessage());
        return List.of();
    }

    @Recover
    public MockEmployee recoverCreateEmployee(RestClientException e, CreateMockEmployeeInput input) {
        log.error("Failed to create employee after retries: {}", e.getMessage());
        throw new RuntimeException("Failed to create employee after multiple retries: " + e.getMessage(), e);
    }

    @Recover
    public MockEmployee recoverGetEmployeeById(RestClientException e, String id) {
        log.error("Failed to fetch employee {} after retries: {}", id, e.getMessage());
        return null;
    }

    @Recover
    public boolean recoverDeleteEmployee(RestClientException e, String name) {
        log.error("Failed to delete employee after retries: {}", e.getMessage());
        throw new RuntimeException("Failed to delete employee after multiple retries: " + e.getMessage(), e);
    }
}
