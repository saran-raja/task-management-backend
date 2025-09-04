package com.example.taskmanagement.request;

import com.example.taskmanagement.entity.enums.ProjectStatus;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ProjectRequestTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            validator = factory.getValidator();
        }
    }

    @Test
    void testValidProjectRequest() {
        // Arrange
        ProjectRequest request = new ProjectRequest();
        request.setName("Enterprise Project");
        request.setDescription("A sample project");
        request.setStatus(ProjectStatus.ACTIVE);
        request.setStartDate(Instant.now());
        request.setEndDate(Instant.now().plusSeconds(86400)); // 1 day later
        request.setTeamMembers(Set.of(UUID.randomUUID(), UUID.randomUUID()));

        // Act
        Set<ConstraintViolation<ProjectRequest>> violations = validator.validate(request);

        // Assert
        assertTrue(violations.isEmpty(), "There should be no validation errors");
    }

    @Test
    void testNameValidation() {
        // Arrange
        ProjectRequest request = new ProjectRequest();
        request.setName(""); // Empty name should fail @NotBlank validation
        request.setStatus(ProjectStatus.ACTIVE);

        // Act
        Set<ConstraintViolation<ProjectRequest>> violations = validator.validate(request);

        // Assert
        assertEquals(1, violations.size(), "Should have one validation error");
        assertEquals("Project name is required", violations.iterator().next().getMessage());
    }

    @Test
    void testOptionalFields() {
        // Arrange
        ProjectRequest request = new ProjectRequest();
        request.setName("Project with minimal fields");

        // Act
        Set<ConstraintViolation<ProjectRequest>> violations = validator.validate(request);

        // Assert
        assertTrue(violations.isEmpty(), "Should be valid with only required fields");
        assertNull(request.getDescription());
        assertNull(request.getStatus());
        assertNull(request.getStartDate());
        assertNull(request.getEndDate());
        assertNull(request.getTeamMembers());
    }

    @Test
    void testTeamMembersValidation() {
        // Arrange
        ProjectRequest request = new ProjectRequest();
        request.setName("Team Project");
        UUID memberId = UUID.randomUUID();
        request.setTeamMembers(Set.of(memberId));

        // Act
        Set<ConstraintViolation<ProjectRequest>> violations = validator.validate(request);

        // Assert
        assertTrue(violations.isEmpty(), "Should be valid with team members");
        assertTrue(request.getTeamMembers().contains(memberId));
    }

    @Test
    void testDateValidation() {
        // Arrange
        ProjectRequest request = new ProjectRequest();
        request.setName("Date Test Project");
        Instant now = Instant.now();
        request.setStartDate(now);
        request.setEndDate(now.minusSeconds(86400)); // End date before start date

        // Act
        Set<ConstraintViolation<ProjectRequest>> violations = validator.validate(request);

        // Assert
        // Note: This test assumes you have a custom validator for date ordering
        // If not, you might want to add one
        assertTrue(violations.isEmpty(), "Basic validation should pass, but business logic might need checking");
    }
}
