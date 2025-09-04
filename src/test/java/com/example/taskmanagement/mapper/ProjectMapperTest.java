package com.example.taskmanagement.mapper;

import com.example.taskmanagement.entity.Project;
import com.example.taskmanagement.entity.enums.ProjectStatus;
import com.example.taskmanagement.request.ProjectRequest;
import com.example.taskmanagement.response.ProjectResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectMapperTest {

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    private ProjectMapper projectMapper;
    private final UUID testUserId = UUID.fromString("4fee5c80-07a2-4dd4-80b5-d4769b2c4f2e");
    private final Instant testTimestamp = Instant.now();

    @AfterEach
    void tearDown() {
        // Clear the security context after each test
        SecurityContextHolder.clearContext();
    }
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        projectMapper = new ProjectMapper();
    }

    private void setupSecurityContext() {
        Authentication authentication = Mockito.mock(Authentication.class);
        SecurityContext securityContext = Mockito.mock(SecurityContext.class);
        
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(testUserId.toString());
        
        SecurityContextHolder.setContext(securityContext);
    }
    
    @Test
    void toEntity_WithRequest_ReturnsProject() {
        // Arrange
        setupSecurityContext();
        ProjectRequest request = new ProjectRequest();
        request.setName("Test Project");
        request.setDescription("Test Description");
        request.setStatus(ProjectStatus.ACTIVE);
        request.setStartDate(Instant.now());
        request.setEndDate(Instant.now().plus(7, ChronoUnit.DAYS));

        // Act
        Project result = projectMapper.toEntity(request);

        // Assert
        assertNotNull(result);
        assertEquals(request.getName(), result.getName());
        assertEquals(request.getDescription(), result.getDescription());
        assertEquals(request.getStatus(), result.getStatus());
        assertEquals(request.getStartDate(), result.getStartDate());
        assertEquals(request.getEndDate(), result.getEndDate());
        assertNotNull(result.getOwner());
    }

    @Test
    void toEntity_WithValidRequest_ReturnsProject() {
        // Arrange
        setupSecurityContext();
        ProjectRequest request = new ProjectRequest();
        request.setName("Test Project");
        request.setDescription("Test Description");
        request.setStatus(ProjectStatus.ACTIVE);
        request.setStartDate(testTimestamp);
        request.setEndDate(testTimestamp.plusSeconds(86400));
        request.setTeamMembers(Set.of(UUID.randomUUID(), UUID.randomUUID()));

        // Act
        Project result = projectMapper.toEntity(request);

        // Assert
        assertAll(
                () -> assertEquals(request.getName(), result.getName()),
                () -> assertEquals(request.getDescription(), result.getDescription()),
                () -> assertEquals(request.getStatus(), result.getStatus()),
                () -> assertEquals(request.getStartDate(), result.getStartDate()),
                () -> assertEquals(request.getEndDate(), result.getEndDate()),
                () -> assertEquals(testUserId, result.getOwner()),
                () -> assertEquals(request.getTeamMembers(), result.getTeam())
        );
    }

    @Test
    void toEntity_WithNullRequest_ReturnsNull() {
        // Act
        Project result = projectMapper.toEntity(null);

        // Assert
        assertNull(result);
    }

    @Test
    void toResponse_WithProject_ReturnsResponse() {
        // Arrange
        Project project = Project.builder()
                .name("Test Project")
                .description("Test Description")
                .status(ProjectStatus.ACTIVE)
                .startDate(testTimestamp)
                .endDate(testTimestamp.plusSeconds(86400))
                .owner(testUserId)
                .team(Set.of(UUID.randomUUID(), UUID.randomUUID()))
                .build();

        // Act
        ProjectResponse result = projectMapper.toResponse(project);

        // Assert
        assertAll(
                () -> assertEquals(project.getName(), result.getName()),
                () -> assertEquals(project.getDescription(), result.getDescription()),
                () -> assertEquals(project.getStatus(), result.getStatus()),
                () -> assertEquals(project.getStartDate(), result.getStartDate()),
                () -> assertEquals(project.getEndDate(), result.getEndDate()),
                () -> assertEquals(project.getOwner(), result.getOwner()),
                () -> assertEquals(project.getTeam(), result.getTeamMembers())
        );
    }

    @Test
    void toResponse_WithNullProject_ReturnsNull() {
        // Act
        ProjectResponse result = projectMapper.toResponse((Project) null);

        // Assert
        assertNull(result);
    }

    @Test
    void toEntity_WithRequestAndExistingProject_UpdatesProject() {
        // Arrange - No security context needed as we're using the existing project's owner
        ProjectRequest request = new ProjectRequest();
        request.setName("Updated Project");
        request.setDescription("Updated Description");
        request.setStatus(ProjectStatus.COMPLETED);
        request.setStartDate(testTimestamp);
        request.setEndDate(testTimestamp.plusSeconds(172800));
        request.setTeamMembers(Set.of(UUID.randomUUID()));

        Project existingProject = Project.builder()
                .name("Old Project")
                .owner(testUserId)
                .build();

        // Act
        Project result = projectMapper.toEntity(request, existingProject);

        // Assert
        assertAll(
                () -> assertSame(existingProject, result, "Should return the same project instance"),
                () -> assertEquals(request.getName(), result.getName(), "Should update name"),
                () -> assertEquals(request.getDescription(), result.getDescription(), "Should update description"),
                () -> assertEquals(request.getStatus(), result.getStatus(), "Should update status"),
                () -> assertEquals(request.getStartDate(), result.getStartDate(), "Should update start date"),
                () -> assertEquals(request.getEndDate(), result.getEndDate(), "Should update end date"),
                () -> assertEquals(testUserId, result.getOwner(), "Should keep existing owner"),
                () -> assertEquals(request.getTeamMembers(), result.getTeam(), "Should update team members")
        );
    }

    @Test
    void toResponseList_WithProjects_ReturnsListOfResponses() {
        // Arrange
        Project project1 = Project.builder()
                .name("Project 1")
                .build();
                
        Project project2 = Project.builder()
                .name("Project 2")
                .build();

        // Act
        var result = Set.of(project1, project2).stream()
                .map(projectMapper::toResponse)
                .collect(Collectors.toList());

        // Assert
        assertEquals(2, result.size(), "Should return list with 2 projects");
        assertTrue(result.stream().anyMatch(p -> p.getName().equals("Project 1")), "Should contain Project 1");
        assertTrue(result.stream().anyMatch(p -> p.getName().equals("Project 2")), "Should contain Project 2");
    }

    @Test
    void toResponseList_WithEmptyList_ReturnsEmptyList() {
        // Act
        var result = Set.<Project>of().stream()
                .map(projectMapper::toResponse)
                .collect(Collectors.toList());

        // Assert
        assertTrue(result.isEmpty(), "Should return empty list");
    }

    @Test
    void toResponseList_WithNull_ReturnsEmptyList() {
        // Act
        var result = projectMapper.toResponse((Project) null);

        // Assert
        assertNull(result, "Should return null for null input");
    }
}
