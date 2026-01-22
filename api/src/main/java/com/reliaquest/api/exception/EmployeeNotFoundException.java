package com.reliaquest.api.exception;

/**
 * Exception thrown when an employee is not found.
 * Returns HTTP 404 when handled by GlobalExceptionHandler.
 */
public class EmployeeNotFoundException extends RuntimeException {

    /**
     * Constructs a new EmployeeNotFoundException with the specified message.
     *
     * @param message the detail message
     */
    public EmployeeNotFoundException(String message) {
        super(message);
    }

    /**
     * Constructs a new EmployeeNotFoundException with the specified message and cause.
     *
     * @param message the detail message
     * @param cause the cause of this exception
     */
    public EmployeeNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
