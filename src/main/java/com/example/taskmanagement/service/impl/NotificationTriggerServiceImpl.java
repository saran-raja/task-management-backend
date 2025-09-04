package com.example.taskmanagement.service.impl;

import com.example.taskmanagement.entity.Notification;
import com.example.taskmanagement.entity.Task;
import com.example.taskmanagement.entity.Project;
import com.example.taskmanagement.entity.Team;
import com.example.taskmanagement.entity.User;
import com.example.taskmanagement.service.NotificationService;
import com.example.taskmanagement.service.NotificationTriggerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationTriggerServiceImpl implements NotificationTriggerService {
    
    private final NotificationService notificationService;

    @Override
    public void notifyTaskAssigned(Task task, User assignee, User assigner) {
        try {
            String message = String.format("You have been assigned to task: %s by %s %s", 
                task.getTitle(), 
                assigner.getFirstName(), 
                assigner.getLastName());
            
            Notification notification = Notification.builder()
                .userId(assignee.getGuuid())
                .message(message)
                .type(Notification.NotificationType.TASK)
                .relatedEntityId(task.getId())
                .relatedEntityType(Notification.RelatedEntityType.TASK)
                .createdAt(Instant.now())
                .read(false)
                .build();
                
            notificationService.createNotification(notification);
            log.info("Task assignment notification sent to user: {}", assignee.getGuuid());
        } catch (Exception e) {
            log.error("Failed to send task assignment notification", e);
        }
    }

    @Override
    public void notifyTaskStatusChanged(Task task, String oldStatus, String newStatus) {
        try {
            if (task.getAssignedTo() != null) {
                String message = String.format("Task '%s' status changed from %s to %s", 
                    task.getTitle(), oldStatus, newStatus);
                
                Notification notification = Notification.builder()
                    .userId(task.getAssignedTo())
                    .message(message)
                    .type(Notification.NotificationType.TASK)
                    .relatedEntityId(task.getId())
                    .relatedEntityType(Notification.RelatedEntityType.TASK)
                    .createdAt(Instant.now())
                    .read(false)
                    .build();
                    
                notificationService.createNotification(notification);
                log.info("Task status change notification sent for task: {}", task.getId());
            }
        } catch (Exception e) {
            log.error("Failed to send task status change notification", e);
        }
    }

    @Override
    public void notifyTaskDueSoon(Task task) {
        try {
            if (task.getAssignedTo() != null) {
                String message = String.format("Task '%s' is due soon on %s", 
                    task.getTitle(), task.getDueDate());
                
                Notification notification = Notification.builder()
                    .userId(task.getAssignedTo())
                    .message(message)
                    .type(Notification.NotificationType.REMINDER)
                    .relatedEntityId(task.getId())
                    .relatedEntityType(Notification.RelatedEntityType.TASK)
                    .createdAt(Instant.now())
                    .read(false)
                    .build();
                    
                notificationService.createNotification(notification);
                log.info("Task due soon notification sent for task: {}", task.getId());
            }
        } catch (Exception e) {
            log.error("Failed to send task due soon notification", e);
        }
    }

    @Override
    public void notifyTaskOverdue(Task task) {
        try {
            if (task.getAssignedTo() != null) {
                String message = String.format("Task '%s' is overdue! Due date was %s", 
                    task.getTitle(), task.getDueDate());
                
                Notification notification = Notification.builder()
                    .userId(task.getAssignedTo())
                    .message(message)
                    .type(Notification.NotificationType.REMINDER)
                    .relatedEntityId(task.getId())
                    .relatedEntityType(Notification.RelatedEntityType.TASK)
                    .createdAt(Instant.now())
                    .read(false)
                    .build();
                    
                notificationService.createNotification(notification);
                log.info("Task overdue notification sent for task: {}", task.getId());
            }
        } catch (Exception e) {
            log.error("Failed to send task overdue notification", e);
        }
    }

    @Override
    public void notifyProjectMemberAdded(Project project, User newMember, User addedBy) {
        try {
            String message = String.format("You have been added to project '%s' by %s %s", 
                project.getName(), 
                addedBy.getFirstName(), 
                addedBy.getLastName());
            
            Notification notification = Notification.builder()
                .userId(newMember.getGuuid())
                .message(message)
                .type(Notification.NotificationType.PROJECT)
                .relatedEntityId(project.getGuuid())
                .relatedEntityType(Notification.RelatedEntityType.PROJECT)
                .createdAt(Instant.now())
                .read(false)
                .build();
                
            notificationService.createNotification(notification);
            log.info("Project member added notification sent to user: {}", newMember.getGuuid());
        } catch (Exception e) {
            log.error("Failed to send project member added notification", e);
        }
    }

    @Override
    public void notifyProjectStatusChanged(Project project, String oldStatus, String newStatus) {
        try {
            if (project.getTeam() != null && !project.getTeam().isEmpty()) {
                String message = String.format("Project '%s' status changed from %s to %s", 
                    project.getName(), oldStatus, newStatus);
                
                for (UUID memberId : project.getTeam()) {
                    Notification notification = Notification.builder()
                        .userId(memberId)
                        .message(message)
                        .type(Notification.NotificationType.PROJECT)
                        .relatedEntityId(project.getGuuid())
                        .relatedEntityType(Notification.RelatedEntityType.PROJECT)
                        .createdAt(Instant.now())
                        .read(false)
                        .build();
                        
                    notificationService.createNotification(notification);
                }
                log.info("Project status change notifications sent for project: {}", project.getGuuid());
            }
        } catch (Exception e) {
            log.error("Failed to send project status change notifications", e);
        }
    }

    @Override
    public void notifyTeamMemberAdded(Team team, User newMember, User addedBy) {
        try {
            String message = String.format("You have been added to team '%s' by %s %s", 
                team.getName(), 
                addedBy.getFirstName(), 
                addedBy.getLastName());
            
            Notification notification = Notification.builder()
                .userId(newMember.getGuuid())
                .message(message)
                .type(Notification.NotificationType.TEAM)
                .relatedEntityId(team.getId())
                .relatedEntityType(Notification.RelatedEntityType.TEAM)
                .createdAt(Instant.now())
                .read(false)
                .build();
                
            notificationService.createNotification(notification);
            log.info("Team member added notification sent to user: {}", newMember.getGuuid());
        } catch (Exception e) {
            log.error("Failed to send team member added notification", e);
        }
    }

    @Override
    public void notifyTeamMemberRemoved(Team team, User removedMember, User removedBy) {
        try {
            String message = String.format("You have been removed from team '%s' by %s %s", 
                team.getName(), 
                removedBy.getFirstName(), 
                removedBy.getLastName());
            
            Notification notification = Notification.builder()
                .userId(removedMember.getGuuid())
                .message(message)
                .type(Notification.NotificationType.TEAM)
                .relatedEntityId(team.getId())
                .relatedEntityType(Notification.RelatedEntityType.TEAM)
                .createdAt(Instant.now())
                .read(false)
                .build();
                
            notificationService.createNotification(notification);
            log.info("Team member removed notification sent to user: {}", removedMember.getGuuid());
        } catch (Exception e) {
            log.error("Failed to send team member removed notification", e);
        }
    }

    @Override
    public void notifySystemEvent(UUID userId, String message, Notification.NotificationType type) {
        try {
            Notification notification = Notification.builder()
                .userId(userId)
                .message(message)
                .type(type)
                .createdAt(Instant.now())
                .read(false)
                .build();
                
            notificationService.createNotification(notification);
            log.info("System notification sent to user: {}", userId);
        } catch (Exception e) {
            log.error("Failed to send system notification", e);
        }
    }
}
