package com.example.taskmanagement.service;

import com.example.taskmanagement.entity.Task;
import com.example.taskmanagement.repository.TaskRepository;
import com.example.taskmanagement.repository.UserRepository;
import com.example.taskmanagement.response.CustomResponse;
import com.example.taskmanagement.service.impl.TaskServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.time.Instant;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TaskServiceImpl taskService;

    private Task testTask;
    private Instant testTimestamp;
    private final String testUserId = "4fee5c80-07a2-4dd4-80b5-d4769b2c4f2e";

    @BeforeEach
    void setUp() {
        testTimestamp = Instant.now();
        testTask = Task.builder()
                .id(UUID.randomUUID())
                .title("Test Task")
                .description("Test Description")
                .status(Task.Status.TODO)
                .priority(Task.Priority.MEDIUM)
                .createdBy(UUID.fromString(testUserId))
                .assignedTo(UUID.fromString(testUserId))
                .createdAt(testTimestamp)
                .updatedAt(testTimestamp)
                .build();
    }

    @Test
    void createTask_WithValidData_ReturnsCreatedTask() {
        // Arrange
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> {
            Task t = invocation.getArgument(0);
            t.setId(UUID.randomUUID());
            t.setCreatedAt(Instant.now());
            t.setUpdatedAt(Instant.now());
            return t;
        });

        Task newTask = Task.builder()
                .title("New Task")
                .description("Task Description")
                .status(Task.Status.TODO)
                .build();

        // Act
        CustomResponse<Task> response = taskService.createTask(newTask, testUserId.toString());

        // Assert
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(201, response.getStatus());
        assertEquals("New Task", response.getData().getTitle());
        assertEquals("Task Description", response.getData().getDescription());
        assertEquals(Task.Status.TODO, response.getData().getStatus());
        assertNotNull(response.getData().getCreatedAt());
        assertNotNull(response.getData().getUpdatedAt());
        assertEquals(UUID.fromString(testUserId), response.getData().getCreatedBy());
        
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void getTask_WithValidId_ReturnsTask() {
        // Arrange
        UUID taskId = testTask.getId();
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(testTask));

        // Act
        CustomResponse<Task> response = taskService.getTask(taskId);

        // Assert
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(taskId, response.getData().getId());
        verify(taskRepository, times(1)).findById(taskId);
    }

    @Test
    void getTask_WithInvalidId_ReturnsNotFoundResponse() {
        // Arrange
        UUID invalidId = UUID.randomUUID();
        when(taskRepository.findById(invalidId)).thenReturn(Optional.empty());

        // Act
        CustomResponse<Task> response = taskService.getTask(invalidId);

        // Assert
        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals(404, response.getStatus());
        verify(taskRepository, times(1)).findById(invalidId);
    }

    @Test
    void updateTask_WithValidData_ReturnsUpdatedTask() {
        // Arrange
        UUID taskId = testTask.getId();
        Task updatedTask = Task.builder()
                .title("Updated Task")
                .description("Updated Description")
                .status(Task.Status.IN_PROGRESS)
                .build();

        when(taskRepository.findById(taskId)).thenReturn(Optional.of(testTask));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> {
            Task savedTask = invocation.getArgument(0);
            savedTask.setUpdatedAt(Instant.now());
            return savedTask;
        });

        // Act
        CustomResponse<Task> response = taskService.updateTask(taskId, updatedTask);

        // Assert
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("Updated Task", response.getData().getTitle());
        assertEquals("Updated Description", response.getData().getDescription());
        assertEquals(Task.Status.IN_PROGRESS, response.getData().getStatus());
        assertNotNull(response.getData().getUpdatedAt());

        verify(taskRepository, times(1)).findById(taskId);
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void deleteTask_WithValidId_DeletesTask() {
        // Arrange
        UUID taskId = testTask.getId();
        when(taskRepository.existsById(taskId)).thenReturn(true);
        doNothing().when(taskRepository).deleteById(taskId);

        // Act
        CustomResponse<Void> response = taskService.deleteTask(taskId);

        // Assert
        assertNotNull(response);
        assertTrue(response.isSuccess());
        verify(taskRepository, times(1)).existsById(taskId);
        verify(taskRepository, times(1)).deleteById(taskId);
    }

    @Test
    void deleteTask_WithNonExistentId_ReturnsNotFoundResponse() {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();
        when(taskRepository.existsById(nonExistentId)).thenReturn(false);

        // Act
        CustomResponse<Void> response = taskService.deleteTask(nonExistentId);

        // Assert
        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals(404, response.getStatus());
        verify(taskRepository, times(1)).existsById(nonExistentId);
        verify(taskRepository, never()).deleteById(any());
    }

    @Test
    void listTasks_WithFilter_ReturnsFilteredTasks() {
        // Arrange
        String query = "important";
        Pageable pageable = PageRequest.of(0, 10, Sort.by("dueDate"));

        Task task1 = Task.builder()
                .id(UUID.randomUUID())
                .title("Important Task 1")
                .description("This is important")
                .status(Task.Status.TODO)
                .build();

        Task task2 = Task.builder()
                .id(UUID.randomUUID())
                .title("Important Task 2")
                .description("Also important")
                .status(Task.Status.IN_PROGRESS)
                .build();

        Page<Task> taskPage = new PageImpl<>(Arrays.asList(task1, task2));

        when(taskRepository.searchByText(eq(query), any(Pageable.class))).thenReturn(taskPage);

        // Act
        CustomResponse<Page<Task>> response = taskService.listTasks(query, pageable);

        // Assert
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(2, response.getData().getTotalElements());
        assertTrue(response.getData().getContent().stream()
                .allMatch(t -> t.getTitle().contains("Important") || t.getDescription().contains("important")));

        verify(taskRepository, times(1)).searchByText(eq(query), any(Pageable.class));
    }

    @Test
    void patchStatus_WithValidStatus_UpdatesStatus() {
        // Arrange
        UUID taskId = testTask.getId();
        Task.Status newStatus = Task.Status.IN_PROGRESS;
        
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(testTask));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> {
            Task t = invocation.getArgument(0);
            t.setUpdatedAt(Instant.now());
            return t;
        });

        // Act
        CustomResponse<Task> response = taskService.patchStatus(taskId, newStatus);

        // Assert
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(newStatus, response.getData().getStatus());
        assertNotNull(response.getData().getUpdatedAt());
        
        verify(taskRepository, times(1)).findById(taskId);
        verify(taskRepository, times(1)).save(any(Task.class));
    }
    
    @Test
    void filterByStatus_WithValidStatus_ReturnsFilteredTasks() {
        // Arrange
        Task.Status status = Task.Status.IN_PROGRESS;
        Pageable pageable = PageRequest.of(0, 10);
        
        Task task1 = Task.builder()
                .id(UUID.randomUUID())
                .title("Task 1")
                .status(status)
                .build();
                
        Task task2 = Task.builder()
                .id(UUID.randomUUID())
                .title("Task 2")
                .status(status)
                .build();
                
        Page<Task> taskPage = new PageImpl<>(Arrays.asList(task1, task2));
        
        when(taskRepository.findByStatus(eq(status), any(Pageable.class))).thenReturn(taskPage);

        // Act
        CustomResponse<Page<Task>> response = taskService.filterByStatus(status, pageable);

        // Assert
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(2, response.getData().getTotalElements());
        assertTrue(response.getData().getContent().stream()
            .allMatch(t -> t.getStatus() == status));
            
        verify(taskRepository, times(1)).findByStatus(eq(status), any(Pageable.class));
    }
    
    @Test
    void filterByPriority_WithValidPriority_ReturnsFilteredTasks() {
        // Arrange
        Task.Priority priority = Task.Priority.HIGH;
        Pageable pageable = PageRequest.of(0, 10);
        
        Task task1 = Task.builder()
                .id(UUID.randomUUID())
                .title("Important Task 1")
                .priority(priority)
                .build();
                
        Task task2 = Task.builder()
                .id(UUID.randomUUID())
                .title("Important Task 2")
                .priority(priority)
                .build();
                
        Page<Task> taskPage = new PageImpl<>(Arrays.asList(task1, task2));
        
        when(taskRepository.findByPriority(eq(priority), any(Pageable.class))).thenReturn(taskPage);

        // Act
        CustomResponse<Page<Task>> response = taskService.filterByPriority(priority, pageable);

        // Assert
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(2, response.getData().getTotalElements());
        assertTrue(response.getData().getContent().stream()
            .allMatch(t -> t.getPriority() == priority));
            
        verify(taskRepository, times(1)).findByPriority(eq(priority), any(Pageable.class));
    }
    
    @Test
    void filterByAssignee_WithValidAssignee_ReturnsFilteredTasks() {
        // Arrange
        UUID assigneeId = UUID.randomUUID();
        Pageable pageable = PageRequest.of(0, 10);
        
        Task task1 = Task.builder()
                .id(UUID.randomUUID())
                .title("Assigned Task 1")
                .assignedTo(assigneeId)
                .build();
                
        Task task2 = Task.builder()
                .id(UUID.randomUUID())
                .title("Assigned Task 2")
                .assignedTo(assigneeId)
                .build();
                
        Page<Task> taskPage = new PageImpl<>(Arrays.asList(task1, task2));
        
        when(taskRepository.findByAssignedTo(eq(assigneeId), any(Pageable.class))).thenReturn(taskPage);

        // Act
        CustomResponse<Page<Task>> response = taskService.filterByAssignee(assigneeId, pageable);

        // Assert
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(2, response.getData().getTotalElements());
        assertTrue(response.getData().getContent().stream()
            .allMatch(t -> t.getAssignedTo().equals(assigneeId)));
            
        verify(taskRepository, times(1)).findByAssignedTo(eq(assigneeId), any(Pageable.class));
    }
    
    @Test
    void filterByProject_WithValidProjectId_ReturnsFilteredTasks() {
        // Arrange
        UUID projectId = UUID.randomUUID();
        Pageable pageable = PageRequest.of(0, 10);
        List<Task> projectTasks = Collections.singletonList(
            Task.builder()
                .id(UUID.randomUUID())
                .title("Project Task")
                .projectId(projectId)
                .build()
        );
        Page<Task> pagedTasks = new PageImpl<>(projectTasks, pageable, projectTasks.size());
        
        when(taskRepository.findByProjectId(projectId, pageable)).thenReturn(pagedTasks);
        
        // Act
        CustomResponse<Page<Task>> response = taskService.filterByProject(projectId, pageable);
        
        // Assert
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(1, response.getData().getContent().size());
        assertEquals("Project Task", response.getData().getContent().get(0).getTitle());
        assertEquals(projectId, response.getData().getContent().get(0).getProjectId());
        verify(taskRepository, times(1)).findByProjectId(projectId, pageable);
    }
    
    @Test
    void updateTask_WithNonExistentId_ReturnsNotFound() {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();
        Task updateData = Task.builder()
                .title("Updated Title")
                .build();
                
        when(taskRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        // Act
        CustomResponse<Task> response = taskService.updateTask(nonExistentId, updateData);

        // Assert
        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals(404, response.getStatus());
        verify(taskRepository, never()).save(any(Task.class));
    }
    
    @Test
    void searchTasks_WithEmptyQuery_ReturnsAllTasks() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<Task> allTasks = new PageImpl<>(Arrays.asList(
            Task.builder().id(UUID.randomUUID()).title("Task 1").build(),
            Task.builder().id(UUID.randomUUID()).title("Task 2").build()
        ));
        
        when(taskRepository.findAll(any(Pageable.class))).thenReturn(allTasks);

        // Act
        CustomResponse<Page<Task>> response = taskService.listTasks("", pageable);

        // Assert
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(2, response.getData().getTotalElements());
        verify(taskRepository, times(1)).findAll(any(Pageable.class));
    }
    
    @Test
    void filterByTag_WithMatchingTag_ReturnsFilteredTasks() {
        // Arrange
        String tag = "urgent";
        Pageable pageable = PageRequest.of(0, 10);
        
        Task task1 = Task.builder()
            .id(UUID.randomUUID())
            .title("Urgent Task 1")
            .tags(Set.of("urgent", "important"))
            .build();
            
        Task task2 = Task.builder()
            .id(UUID.randomUUID())
            .title("Urgent Task 2")
            .tags(Set.of("urgent", "high-priority"))
            .build();
            
        List<Task> taggedTasks = Arrays.asList(task1, task2);
        Page<Task> pagedTasks = new PageImpl<>(taggedTasks, pageable, taggedTasks.size());
        
        when(taskRepository.findByTagsContaining(tag, pageable)).thenReturn(pagedTasks);
        
        // Act
        CustomResponse<Page<Task>> response = taskService.filterByTag(tag, pageable);
        
        // Assert
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(2, response.getData().getContent().size());
        assertTrue(response.getData().getContent().stream()
            .allMatch(task -> task.getTags() != null && task.getTags().contains(tag)));
        verify(taskRepository, times(1)).findByTagsContaining(tag, pageable);
    }
    
    @Test
    void filterByTag_WithNoMatchingTag_ReturnsEmptyList() {
        // Arrange
        String tag = "nonexistent";
        Pageable pageable = PageRequest.of(0, 10);
        Page<Task> emptyPage = new PageImpl<>(Collections.emptyList(), pageable, 0);
        
        when(taskRepository.findByTagsContaining(tag, pageable)).thenReturn(emptyPage);
        
        // Act
        CustomResponse<Page<Task>> response = taskService.filterByTag(tag, pageable);
        
        // Assert
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertTrue(response.getData().isEmpty());
        assertEquals("No tasks found with tag: " + tag, response.getMessage());
        verify(taskRepository, times(1)).findByTagsContaining(tag, pageable);
    }
    
    @Test
    void filterByTag_WithEmptyTag_ReturnsEmptyResult() {
        // Arrange
        String emptyTag = " ";
        Pageable pageable = PageRequest.of(0, 10);
        
        // The actual implementation doesn't trim the tag, so we'll mock the repository
        // to return an empty page when called with the exact empty string
        Page<Task> emptyPage = new PageImpl<>(Collections.emptyList(), pageable, 0);
        when(taskRepository.findByTagsContaining(eq(" "), any(Pageable.class))).thenReturn(emptyPage);
        
        // Act
        CustomResponse<Page<Task>> response = taskService.filterByTag(emptyTag, pageable);
        
        // Assert
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertTrue(response.getData().isEmpty());
        assertEquals("No tasks found with tag:  ", response.getMessage()); // Note the two spaces
        verify(taskRepository, times(1)).findByTagsContaining(eq(" "), any(Pageable.class));
    }
    
    @Test
    void patchStatus_WithValidStatus_UpdatesTaskStatus() {
        // Arrange
        UUID taskId = testTask.getId();
        Task.Status newStatus = Task.Status.IN_PROGRESS;
        
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(testTask));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> {
            Task t = invocation.getArgument(0);
            t.setUpdatedAt(Instant.now());
            return t;
        });
        
        // Act
        CustomResponse<Task> response = taskService.patchStatus(taskId, newStatus);
        
        // Assert
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(newStatus, response.getData().getStatus());
        assertNotNull(response.getData().getUpdatedAt());
        verify(taskRepository, times(1)).findById(taskId);
        verify(taskRepository, times(1)).save(any(Task.class));
    }
}
