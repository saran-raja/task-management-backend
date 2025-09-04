package com.example.taskmanagement.response;

import com.example.taskmanagement.entity.enums.ProjectStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ProjectResponseTest {

    @Test
    void testBuilderPattern() {
        // Arrange
        UUID projectId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        UUID teamMember1 = UUID.randomUUID();
        UUID teamMember2 = UUID.randomUUID();
        Instant now = Instant.now();
        Instant startDate = now.minusSeconds(86400); // 1 day ago
        Instant endDate = now.plusSeconds(86400 * 30); // 30 days from now

        // Act
        ProjectResponse response = ProjectResponse.builder()
                .id(projectId)
                .name("Enterprise Project")
                .description("A sample project for testing")
                .status(ProjectStatus.ACTIVE)
                .startDate(startDate)
                .endDate(endDate)
                .owner(ownerId)
                .teamMembers(Set.of(teamMember1, teamMember2))
                .createdAt(now)
                .updatedAt(now)
                .build();

        // Assert
        assertAll(
                () -> assertEquals(projectId, response.getId()),
                () -> assertEquals("Enterprise Project", response.getName()),
                () -> assertEquals("A sample project for testing", response.getDescription()),
                () -> assertEquals(ProjectStatus.ACTIVE, response.getStatus()),
                () -> assertEquals(startDate, response.getStartDate()),
                () -> assertEquals(endDate, response.getEndDate()),
                () -> assertEquals(ownerId, response.getOwner()),
                () -> assertEquals(2, response.getTeamMembers().size()),
                () -> assertTrue(response.getTeamMembers().containsAll(Set.of(teamMember1, teamMember2))),
                () -> assertEquals(now, response.getCreatedAt()),
                () -> assertEquals(now, response.getUpdatedAt())
        );
    }

    @Test
    void testEqualsAndHashCode() {
        // Arrange
        UUID projectId = UUID.randomUUID();
        ProjectResponse response1 = ProjectResponse.builder()
                .id(projectId)
                .name("Project A")
                .build();

        ProjectResponse response2 = ProjectResponse.builder()
                .id(projectId)
                .name("Project A")
                .build();

        ProjectResponse differentResponse = ProjectResponse.builder()
                .id(UUID.randomUUID())
                .name("Project B")
                .build();

        // Assert
        assertEquals(response1, response2, "Responses with same ID should be equal");
        assertEquals(response1.hashCode(), response2.hashCode(), "Hash codes should be equal for equal objects");
        assertNotEquals(response1, differentResponse, "Responses with different IDs should not be equal");
    }

    @Test
    void testToString() {
        // Arrange
        UUID projectId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        ProjectResponse response = ProjectResponse.builder()
                .id(projectId)
                .name("Test Project")
                .build();

        // Act
        String toStringResult = response.toString();

        // Assert
        assertAll(
                () -> assertTrue(toStringResult.contains("id=123e4567-e89b-12d3-a456-426614174000"),
                        "Should contain the project ID"),
                () -> assertTrue(toStringResult.contains("name=Test Project"),
                        "Should contain the project name")
        );
    }

    @Test
    void testLombokAnnotations() {
        // This test verifies that Lombok annotations are working correctly
        ProjectResponse response = ProjectResponse.builder().build();
        assertNotNull(response, "Should be able to create instance with builder");
        
        // Test that builder works
        ProjectResponse built = ProjectResponse.builder()
                .name("Test")
                .build();
        assertEquals("Test", built.getName(), "Should be able to set and get name");
    }
}
