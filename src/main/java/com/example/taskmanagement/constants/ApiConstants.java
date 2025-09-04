package com.example.taskmanagement.constants;

/**
 * Contains constants for API response messages and error codes.
 * Follows the pattern: [MODULE]-[TYPE]-[NUMBER] for codes
 * Example: AUTH-ERR-001 for Authentication Error 001
 */
public final class ApiConstants {
    private ApiConstants() {
        // Prevent instantiation
    }

    // Common
    public static final String COMMON_SUCCESS_C = "SUCCESS-001";
    public static final String COMMON_SUCCESS_M = "Operation completed successfully";
    public static final String COMMON_NOT_FOUND_C = "COMMON-ERR-001";
    public static final String COMMON_NOT_FOUND_M = "Requested resource not found";
    public static final String COMMON_INVALID_INPUT_C = "COMMON-ERR-002";
    public static final String COMMON_INVALID_INPUT_M = "Invalid input provided";
    public static final String COMMON_ACCESS_DENIED_C = "AUTH-ERR-001";
    public static final String COMMON_ACCESS_DENIED_M = "Access denied. You don't have permission to perform this action";

    // Authentication
    public static final String AUTH_SUCCESS_C = "AUTH-SUCC-001";
    public static final String AUTH_SUCCESS_M = "Authentication successful";
    public static final String AUTH_INVALID_CREDENTIALS_C = "AUTH-ERR-002";
    public static final String AUTH_INVALID_CREDENTIALS_M = "Invalid username or password";
    public static final String AUTH_TOKEN_EXPIRED_C = "AUTH-ERR-003";
    public static final String AUTH_TOKEN_EXPIRED_M = "Authentication token has expired";
    public static final String AUTH_TOKEN_INVALID_C = "AUTH-ERR-004";
    public static final String AUTH_TOKEN_INVALID_M = "Invalid authentication token";
    public static final String AUTH_REFRESH_TOKEN_EXPIRED_C = "AUTH-ERR-005";
    public static final String AUTH_REFRESH_TOKEN_EXPIRED_M = "Refresh token has expired";
    public static final String AUTH_ACCOUNT_LOCKED_C = "AUTH-ERR-006";
    public static final String AUTH_ACCOUNT_LOCKED_M = "Account is temporarily locked due to too many failed login attempts. Please try again in %d minutes";
    

    // User
    public static final String USER_CREATED_C = "USER-SUCC-001";
    public static final String USER_CREATED_M = "User created successfully";
    public static final String USER_UPDATED_C = "USER-SUCC-002";
    public static final String USER_UPDATED_M = "User updated successfully";
    public static final String USER_EMAIL_EXISTS_C = "USER-ERR-001";
    public static final String USER_EMAIL_EXISTS_M = "Email already in use";
    public static final String USER_NOT_FOUND_C = "USER-ERR-002";
    public static final String USER_NOT_FOUND_M = "User not found";
    public static final String USER_PASSWORD_RESET_INITIATED_C = "USER-SUCC-003";
    public static final String USER_PASSWORD_RESET_INITIATED_M = "If the email exists, a password reset link has been sent";
    public static final String USER_LIST_RETRIEVED_C = "USER-SUCC-004";
    public static final String USER_LIST_RETRIEVED_M = "Users retrieved successfully";
    public static final String USER_RETRIEVED_C = "USER-SUCC-005";
    public static final String USER_RETRIEVED_M = "User retrieved successfully";
    public static final String USER_DELETED_C = "USER-SUCC-006";
    public static final String USER_DELETED_M = "User deleted successfully";
    public static final String USER_ROLES_UPDATED_C = "USER-SUCC-007";
    public static final String USER_ROLES_UPDATED_M = "User roles updated successfully";
    
    // Role
    public static final String ROLE_NOT_FOUND_C = "ROLE-ERR-001";
    public static final String ROLE_NOT_FOUND_M = "One or more roles not found";

    // Task
    public static final String TASK_CREATED_C = "TASK-SUCC-001";
    public static final String TASK_CREATED_M = "Task created successfully";
    public static final String TASK_UPDATED_C = "TASK-SUCC-002";
    public static final String TASK_UPDATED_M = "Task updated successfully";
    public static final String TASK_NOT_FOUND_C = "TASK-ERR-001";
    public static final String TASK_NOT_FOUND_M = "Task not found";
    public static final String TASK_ACCESS_DENIED_C = "TASK-ERR-002";
    public static final String TASK_ACCESS_DENIED_M = "You don't have permission to modify this task";

    // Project
    public static final String PROJECT_CREATED_C = "PROJ-SUCC-001";
    public static final String PROJECT_CREATED_M = "Project created successfully";
    public static final String PROJECT_NOT_FOUND_C = "PROJ-ERR-001";
    public static final String PROJECT_NOT_FOUND_M = "Project not found";
    public static final String PROJECT_ACCESS_DENIED_C = "PROJ-ERR-002";
    public static final String PROJECT_ACCESS_DENIED_M = "You don't have permission to modify this project";

    // Team
    public static final String TEAM_CREATED_C = "TEAM-SUCC-001";
    public static final String TEAM_CREATED_M = "Team created successfully";
    public static final String TEAM_NOT_FOUND_C = "TEAM-ERR-001";
    public static final String TEAM_NOT_FOUND_M = "Team not found";
    public static final String TEAM_MEMBER_ADDED_C = "TEAM-SUCC-002";
    public static final String TEAM_MEMBER_ADDED_M = "Member added to team successfully";
    public static final String TEAM_MEMBER_REMOVED_C = "TEAM-SUCC-003";
    public static final String TEAM_MEMBER_REMOVED_M = "Member removed from team successfully";
    public static final String TEAM_MEMBER_NOT_FOUND_C = "TEAM-ERR-002";
    public static final String TEAM_MEMBER_NOT_FOUND_M = "Team member not found";

    // Validation
    public static final String VALIDATION_ERROR_C = "VALID-ERR-001";
    public static final String VALIDATION_ERROR_M = "Validation failed";
    public static final String FIELD_REQUIRED_C = "VALID-ERR-002";
    public static final String FIELD_REQUIRED_M = "%s is required";
    public static final String FIELD_INVALID_EMAIL_C = "VALID-ERR-003";
    public static final String FIELD_INVALID_EMAIL_M = "Invalid email format";
    public static final String FIELD_MIN_LENGTH_C = "VALID-ERR-004";
    public static final String FIELD_MIN_LENGTH_M = "%s must be at least %d characters";
    public static final String FIELD_MAX_LENGTH_C = "VALID-ERR-005";
    public static final String FIELD_MAX_LENGTH_M = "%s must not exceed %d characters";
    
    /**
     * Role names used in the application.
     * These should match the role names in the database.
     */
    public static final class Role {
        public static final String ADMIN = "ADMIN";
        public static final String TEAM_MEMBER = "TEAM_MEMBER";
        
        private Role() {
            // Private constructor to prevent instantiation
        }
    }
}
