package com.example.taskmanagement.service;

import com.example.taskmanagement.entity.Notification;
import com.example.taskmanagement.entity.Task;
import com.example.taskmanagement.entity.Project;
import com.example.taskmanagement.entity.Team;
import com.example.taskmanagement.entity.User;

import java.util.UUID;

/**
 * Service interface for triggering automatic notifications based on system events.
 */
public interface NotificationTriggerService {
    
    /**
     * Trigger notification when a task is assigned to a user
     */
    void notifyTaskAssigned(Task task, User assignee, User assigner);
    
    /**
     * Trigger notification when a task status changes
     */
    void notifyTaskStatusChanged(Task task, String oldStatus, String newStatus);
    
    /**
     * Trigger notification when a task is due soon
     */
    void notifyTaskDueSoon(Task task);
    
    /**
     * Trigger notification when a task is overdue
     */
    void notifyTaskOverdue(Task task);
    
    /**
     * Trigger notification when a user is added to a project
     */
    void notifyProjectMemberAdded(Project project, User newMember, User addedBy);
    
    /**
     * Trigger notification when a project status changes
     */
    void notifyProjectStatusChanged(Project project, String oldStatus, String newStatus);
    
    /**
     * Trigger notification when a user is added to a team
     */
    void notifyTeamMemberAdded(Team team, User newMember, User addedBy);
    
    /**
     * Trigger notification when a team member is removed
     */
    void notifyTeamMemberRemoved(Team team, User removedMember, User removedBy);
    
    /**
     * Trigger notification for general system events
     */
    void notifySystemEvent(UUID userId, String message, Notification.NotificationType type);
}
