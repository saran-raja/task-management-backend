package com.example.taskmanagement.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;

class ResourceNotFoundExceptionTest {

    @Test
    void testConstructorWithMessage() {
        // Arrange
        String errorMessage = "Resource not found";

        // Act
        ResourceNotFoundException exception = new ResourceNotFoundException(errorMessage);

        // Assert
        assertEquals(errorMessage, exception.getMessage());
        assertEquals(HttpStatus.NOT_FOUND.value(), 404); // Verify @ResponseStatus
    }

    @Test
    void testConstructorWithResourceAndField() {
        // Arrange
        String resourceName = "User";
        String fieldName = "id";
        Object fieldValue = "123";
        String expectedMessage = "User not found with id: '123'";

        // Act
        ResourceNotFoundException exception = new ResourceNotFoundException(
                resourceName, fieldName, fieldValue);

        // Assert
        assertEquals(expectedMessage, exception.getMessage());
        assertEquals(HttpStatus.NOT_FOUND.value(), 404); // Verify @ResponseStatus
    }

    @Test
    void testExceptionInheritance() {
        // Arrange & Act
        ResourceNotFoundException exception = new ResourceNotFoundException("Test");

        // Assert
        assertTrue(exception instanceof RuntimeException,
                "ResourceNotFoundException should be a subclass of RuntimeException");
    }
}
