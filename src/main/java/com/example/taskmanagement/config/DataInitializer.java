package com.example.taskmanagement.config;

import com.example.taskmanagement.entity.Role;
import com.example.taskmanagement.entity.User;
import com.example.taskmanagement.entity.Permission;
import java.util.Set;
import com.example.taskmanagement.repository.RoleRepository;
import com.example.taskmanagement.repository.UserRepository;
import com.example.taskmanagement.repository.PermissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;


import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@Profile("!prod") // Only run in non-production environments
@RequiredArgsConstructor
public class DataInitializer {
    
    @Value("${app.admin.username}")
    private String adminUsername;
    
    @Value("${app.admin.password}")
    private String adminPassword;
    
    @Value("${app.admin.email}")
    private String adminEmail;
    
    @Value("${app.admin.firstName}")
    private String adminFirstName;
    
    @Value("${app.admin.lastName}")
    private String adminLastName;
    
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initAdminUser() {
        log.info("Initializing admin user...");
        log.info("Admin username: {}", adminUsername);
        log.info("Admin email: {}", adminEmail);
        
        return args -> {
            log.info("Creating comprehensive permissions...");
            
            // Initialize all permissions
            initializePermissions();
            
            // Get key permissions for TEAM_MEMBER role creation
            Permission taskCreate = permissionRepository.findByName("TASK_CREATE").orElse(null);
            Permission projectView = permissionRepository.findByName("PROJECT_VIEW").orElse(null);

            log.info("Ensuring ADMIN role exists...");
            // Create ADMIN role if it doesn't exist
            Role adminRole = roleRepository.findByName("ADMIN")
                .orElseGet(() -> {
                    log.info("Creating ADMIN role...");
                    Role role = new Role();
                    role.setName("ADMIN");
                    role.setDescription("System Administrator with full access");
                    role.setActive(true);
                    // Admin gets all permissions
                    role.setPermissions(Set.copyOf(permissionRepository.findAll()));
                    Role savedRole = roleRepository.save(role);
                    log.info("Created ADMIN role with ID: {}", savedRole.getId());
                    return savedRole;
                });

            log.info("Ensuring TEAM_MEMBER role exists...");
            // Create TEAM_MEMBER role if it doesn't exist
            Role memberRole = roleRepository.findByName("TEAM_MEMBER")
                .orElseGet(() -> {
                    log.info("Creating TEAM_MEMBER role...");
                    Role role = new Role();
                    role.setName("TEAM_MEMBER");
                    role.setDescription("Standard team member with basic permissions");
                    role.setActive(true);
                    role.setPermissions(Set.of(taskCreate, projectView));
                    Role savedRole = roleRepository.save(role);
                    log.info("Created TEAM_MEMBER role with ID: {}", savedRole.getId());
                    return savedRole;
                });

            // Create admin user if it doesn't exist
            if (!userRepository.existsByUsername(adminUsername)) {
                log.info("Creating admin user: {}", adminUsername);
                try {
                    User admin = new User();
                    admin.setUsername(adminUsername);
                    admin.setEmail(adminEmail);
                    admin.setPassword(passwordEncoder.encode(adminPassword));
                    admin.setFirstName(adminFirstName);
                    admin.setLastName(adminLastName);
                    admin.setStatus(User.AccountStatus.ACTIVE);
                    admin.setRoles(Set.of(adminRole, memberRole));
                    
                    User savedAdmin = userRepository.save(admin);
                    log.info("Successfully created admin user with ID: {}", savedAdmin.getGuuid());
                    log.warn("IMPORTANT: Change the default admin password immediately after first login!");
                } catch (Exception e) {
                    log.error("Failed to create admin user", e);
                    throw e;
                }
            } else {
                log.info("Admin user '{}' already exists, skipping creation", adminUsername);
            }
        };
    }

    private void initializePermissions() {
        log.info("Initializing comprehensive permissions...");
        
        // User Management Permissions
        createPermissionIfNotExists("USER_CREATE", "Create new users", "USERS", "USER", "CREATE");
        createPermissionIfNotExists("USER_VIEW", "View user details", "USERS", "USER", "READ");
        createPermissionIfNotExists("USER_EDIT", "Edit user information", "USERS", "USER", "UPDATE");
        createPermissionIfNotExists("USER_DELETE", "Delete users", "USERS", "USER", "DELETE");
        createPermissionIfNotExists("USER_ASSIGN_ROLES", "Assign roles to users", "USERS", "USER", "ASSIGN");
        createPermissionIfNotExists("USER_MANAGE_STATUS", "Activate/deactivate users", "USERS", "USER", "MANAGE");
        createPermissionIfNotExists("USER_VIEW_ACTIVITY", "View user activity logs", "USERS", "USER", "VIEW_ACTIVITY");
        createPermissionIfNotExists("USER_BULK_OPERATIONS", "Perform bulk user operations", "USERS", "USER", "BULK_OPERATIONS");

        // Project Management Permissions
        createPermissionIfNotExists("PROJECT_CREATE", "Create new projects", "PROJECTS", "PROJECT", "CREATE");
        createPermissionIfNotExists("PROJECT_VIEW", "View project details", "PROJECTS", "PROJECT", "READ");
        createPermissionIfNotExists("PROJECT_VIEW_DETAIL", "View project detail page", "PROJECTS", "PROJECT", "VIEW_DETAIL");
        createPermissionIfNotExists("PROJECT_EDIT", "Edit project information", "PROJECTS", "PROJECT", "UPDATE");
        createPermissionIfNotExists("PROJECT_DELETE", "Delete projects", "PROJECTS", "PROJECT", "DELETE");
        createPermissionIfNotExists("PROJECT_ASSIGN_MEMBERS", "Assign members to projects", "PROJECTS", "PROJECT", "ASSIGN");
        createPermissionIfNotExists("PROJECT_MANAGE_STATUS", "Change project status", "PROJECTS", "PROJECT", "MANAGE");
        createPermissionIfNotExists("PROJECT_VIEW_STATISTICS", "View project statistics", "PROJECTS", "PROJECT", "VIEW_STATS");
        createPermissionIfNotExists("PROJECT_MANAGE_SETTINGS", "Manage project settings", "PROJECTS", "PROJECT", "MANAGE_SETTINGS");

        // Task Management Permissions
        createPermissionIfNotExists("TASK_VIEW", "View tasks", "TASKS", "TASK", "READ");
        createPermissionIfNotExists("TASK_VIEW_DETAIL", "View task detail page", "TASKS", "TASK", "VIEW_DETAIL");
        createPermissionIfNotExists("TASK_CREATE", "Create new tasks", "TASKS", "TASK", "CREATE");
        createPermissionIfNotExists("TASK_EDIT", "Edit tasks", "TASKS", "TASK", "UPDATE");
        createPermissionIfNotExists("TASK_DELETE", "Delete tasks", "TASKS", "TASK", "DELETE");
        createPermissionIfNotExists("TASK_ASSIGN", "Assign tasks to users", "TASKS", "TASK", "ASSIGN");
        createPermissionIfNotExists("TASK_CHANGE_STATUS", "Change task status", "TASKS", "TASK", "CHANGE_STATUS");
        createPermissionIfNotExists("TASK_MANAGE_DEPENDENCIES", "Manage task dependencies", "TASKS", "TASK", "MANAGE_DEPENDENCIES");
        createPermissionIfNotExists("TASK_MANAGE_ATTACHMENTS", "Manage task attachments", "TASKS", "TASK", "MANAGE_ATTACHMENTS");
        createPermissionIfNotExists("TASK_VIEW_COMMENTS", "View task comments", "TASKS", "TASK", "VIEW_COMMENTS");
        createPermissionIfNotExists("TASK_ADD_COMMENTS", "Add comments to tasks", "TASKS", "TASK", "ADD_COMMENTS");
        createPermissionIfNotExists("TASK_MANAGE_TEMPLATES", "Manage task templates", "TASKS", "TASK", "MANAGE_TEMPLATES");

        // Team Management Permissions
        createPermissionIfNotExists("TEAM_CREATE", "Create new teams", "TEAMS", "TEAM", "CREATE");
        createPermissionIfNotExists("TEAM_VIEW", "View team details", "TEAMS", "TEAM", "READ");
        createPermissionIfNotExists("TEAM_VIEW_DETAIL", "View team detail page", "TEAMS", "TEAM", "VIEW_DETAIL");
        createPermissionIfNotExists("TEAM_EDIT", "Edit team information", "TEAMS", "TEAM", "UPDATE");
        createPermissionIfNotExists("TEAM_DELETE", "Delete teams", "TEAMS", "TEAM", "DELETE");
        createPermissionIfNotExists("TEAM_MANAGE_MEMBERS", "Manage team members", "TEAMS", "TEAM", "MANAGE_MEMBERS");
        createPermissionIfNotExists("TEAM_ASSIGN_ROLES", "Assign roles within team", "TEAMS", "TEAM", "ASSIGN_ROLES");
        createPermissionIfNotExists("TEAM_VIEW_STATISTICS", "View team statistics", "TEAMS", "TEAM", "VIEW_STATS");
        createPermissionIfNotExists("TEAM_MANAGE_PROJECTS", "Manage team projects", "TEAMS", "TEAM", "MANAGE_PROJECTS");

        // Reports & Analytics Permissions
        createPermissionIfNotExists("REPORT_VIEW_DASHBOARD", "View analytics dashboard", "REPORTS", "REPORT", "VIEW_DASHBOARD");
        createPermissionIfNotExists("REPORT_VIEW_PRODUCTIVITY", "View productivity reports", "REPORTS", "REPORT", "VIEW_PRODUCTIVITY");
        createPermissionIfNotExists("REPORT_VIEW_TEAM_WORKLOAD", "View team workload reports", "REPORTS", "REPORT", "VIEW_WORKLOAD");
        createPermissionIfNotExists("REPORT_EXPORT_DATA", "Export report data", "REPORTS", "REPORT", "EXPORT");
        createPermissionIfNotExists("REPORT_CREATE_CUSTOM", "Create custom reports", "REPORTS", "REPORT", "CREATE_CUSTOM");
        createPermissionIfNotExists("REPORT_SCHEDULE", "Schedule automated reports", "REPORTS", "REPORT", "SCHEDULE");

        // Notification Management Permissions
        createPermissionIfNotExists("NOTIFICATION_VIEW", "View notifications", "NOTIFICATIONS", "NOTIFICATION", "READ");
        createPermissionIfNotExists("NOTIFICATION_MANAGE", "Manage notification settings", "NOTIFICATIONS", "NOTIFICATION", "MANAGE");
        createPermissionIfNotExists("NOTIFICATION_SEND", "Send notifications to users", "NOTIFICATIONS", "NOTIFICATION", "SEND");
        createPermissionIfNotExists("NOTIFICATION_BROADCAST", "Send broadcast notifications", "NOTIFICATIONS", "NOTIFICATION", "BROADCAST");

        // Role & Permission Management Permissions
        createPermissionIfNotExists("ROLE_CREATE", "Create new roles", "ADMIN", "ROLE", "CREATE");
        createPermissionIfNotExists("ROLE_VIEW", "View role details", "ADMIN", "ROLE", "READ");
        createPermissionIfNotExists("ROLE_EDIT", "Edit role information", "ADMIN", "ROLE", "UPDATE");
        createPermissionIfNotExists("ROLE_DELETE", "Delete roles", "ADMIN", "ROLE", "DELETE");
        createPermissionIfNotExists("ROLE_ASSIGN_PERMISSIONS", "Assign permissions to roles", "ADMIN", "ROLE", "ASSIGN_PERMISSIONS");
        createPermissionIfNotExists("PERMISSION_VIEW", "View all permissions", "ADMIN", "PERMISSION", "READ");
        createPermissionIfNotExists("PERMISSION_MANAGE", "Manage system permissions", "ADMIN", "PERMISSION", "MANAGE");

        // System Administration Permissions
        createPermissionIfNotExists("SYSTEM_VIEW_LOGS", "View system logs", "ADMIN", "SYSTEM", "VIEW_LOGS");
        createPermissionIfNotExists("SYSTEM_MANAGE_SETTINGS", "Manage system settings", "ADMIN", "SYSTEM", "MANAGE_SETTINGS");
        createPermissionIfNotExists("SYSTEM_BACKUP", "Perform system backup", "ADMIN", "SYSTEM", "BACKUP");
        createPermissionIfNotExists("SYSTEM_MAINTENANCE", "Perform system maintenance", "ADMIN", "SYSTEM", "MAINTENANCE");
        createPermissionIfNotExists("SYSTEM_VIEW_ANALYTICS", "View system analytics", "ADMIN", "SYSTEM", "VIEW_ANALYTICS");

        // File & Document Management Permissions
        createPermissionIfNotExists("FILE_UPLOAD", "Upload files and documents", "FILES", "FILE", "UPLOAD");
        createPermissionIfNotExists("FILE_DOWNLOAD", "Download files and documents", "FILES", "FILE", "DOWNLOAD");
        createPermissionIfNotExists("FILE_DELETE", "Delete files and documents", "FILES", "FILE", "DELETE");
        createPermissionIfNotExists("FILE_MANAGE", "Manage file permissions", "FILES", "FILE", "MANAGE");

        log.info("Permissions initialization completed");
    }

    private void createPermissionIfNotExists(String name, String description, String category, String resource, String action) {
        if (!permissionRepository.findByName(name).isPresent()) {
            Permission permission = Permission.builder()
                .name(name)
                .description(description)
                .category(category)
                .resource(resource)
                .action(action)
                .build();
            permissionRepository.save(permission);
            log.debug("Created permission: {}", name);
        }
    }
}
