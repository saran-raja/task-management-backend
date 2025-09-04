# Task Management API Documentation

## Base URL
`/api`

## Authentication
All endpoints except `/api/auth/**` require authentication via JWT token in the `Authorization` header.

## API Endpoints

### Authentication

#### Register a new user
- **Endpoint**: `POST /api/auth/register`
- **Description**: Creates a new user account
- **Request Body**: 
  ```json
  {
    "username": "string",
    "email": "string",
    "password": "string",
    "fullName": "string"
  }
  ```
- **Responses**:
  - 200: User registered successfully
  - 400: Invalid input or username/email already exists

#### Login
- **Endpoint**: `POST /api/auth/login`
- **Description**: Authenticates a user and returns JWT tokens
- **Request Body**: 
  ```json  {
    "usernameOrEmail": "string",
    "password": "string"
  }
  ```
- **Responses**:
  - 200: Authentication successful, returns tokens
  - 401: Invalid credentials

#### Refresh Token
- **Endpoint**: `POST /api/auth/refresh`
- **Description**: Refreshes the access token using a valid refresh token
- **Request Params**:
  - `refreshToken`: string (required)
- **Responses**:
  - 200: New access token generated
  - 401: Invalid refresh token

### Tasks

#### List Tasks
- **Endpoint**: `GET /api/tasks`
- **Description**: Retrieves a paginated list of tasks with optional filtering
- **Query Parameters**:
  - `page`: number (default: 0)
  - `size`: number (default: 20)
  - `filter`: string (e.g., "status:OPEN,priority:HIGH")
- **Responses**:
  - 200: Tasks retrieved successfully

#### Create Task
- **Endpoint**: `POST /api/tasks`
- **Description**: Creates a new task
- **Request Body**: 
  ```json
  {
    "title": "string",
    "description": "string",
    "status": "TODO" | "IN_PROGRESS" | "IN_REVIEW" | "DONE" | "CANCELLED" | "BLOCKED",
    "priority": "LOW" | "MEDIUM" | "HIGH" | "URGENT",
    "dueDate": "string (ISO-8601)",
    "projectId": "UUID",
    "assigneeId": "UUID"
  }
  ```
- **Responses**:
  - 201: Task created successfully
  - 400: Invalid input

#### Get Task by ID
- **Endpoint**: `GET /api/tasks/{id}`
- **Description**: Retrieves a specific task by ID
- **Path Parameters**:
  - `id`: UUID (required)
- **Responses**:
  - 200: Task retrieved successfully
  - 404: Task not found

#### Update Task
- **Endpoint**: `PUT /api/tasks/{id}`
- **Description**: Updates an existing task
- **Path Parameters**:
  - `id`: UUID (required)
- **Request Body**: 
  ```json
  {
    "title": "string",
    "description": "string",
    "status": "TODO" | "IN_PROGRESS" | "IN_REVIEW" | "DONE" | "CANCELLED" | "BLOCKED",
    "priority": "LOW" | "MEDIUM" | "HIGH" | "URGENT",
    "dueDate": "string (ISO-8601)",
    "projectId": "UUID",
    "assigneeId": "UUID"
  }
  ```
- **Responses**:
  - 200: Task updated successfully
  - 400: Invalid input
  - 404: Task not found

#### Delete Task
- **Endpoint**: `DELETE /api/tasks/{id}`
- **Description**: Deletes a task by ID
- **Path Parameters**:
  - `id`: UUID (required)
- **Responses**:
  - 200: Task deleted successfully
  - 404: Task not found

#### Update Task Status
- **Endpoint**: `PATCH /api/tasks/{id}/status`
- **Description**: Updates only the status of a task
- **Path Parameters**:
  - `id`: UUID (required)
- **Query Parameters**:
  - `status`: string (required) - New status value
- **Responses**:
  - 200: Status updated successfully
  - 400: Invalid status
  - 404: Task not found

#### Search Tasks
- **Endpoint**: `GET /api/tasks/search`
- **Description**: Full-text search across task titles and descriptions
- **Query Parameters**:
  - `q`: string (required)
  - `page`: number (default: 0)
  - `size`: number (default: 20)
- **Responses**:
  - 200: Search results returned

#### Filter Tasks by Status
- **Endpoint**: `GET /api/tasks/filter/status`
- **Description**: Filters tasks by status
- **Query Parameters**:
  - `status`: string (required)
  - `page`: number (default: 0)
  - `size`: number (default: 20)
- **Responses**:
  - 200: Filtered tasks returned

#### Filter Tasks by Priority
- **Endpoint**: `GET /api/tasks/filter/priority`
- **Description**: Filters tasks by priority
- **Query Parameters**:
  - `priority`: string (required)
  - `page`: number (default: 0)
  - `size`: number (default: 20)
- **Responses**:
  - 200: Filtered tasks returned

#### Filter Tasks by Assignee
- **Endpoint**: `GET /api/tasks/filter/assignee`
- **Description**: Filters tasks by assignee
- **Query Parameters**:
  - `assigneeId`: UUID (required)
  - `page`: number (default: 0)
  - `size`: number (default: 20)
- **Responses**:
  - 200: Filtered tasks returned

#### Filter Tasks by Project
- **Endpoint**: `GET /api/tasks/filter/project`
- **Description**: Filters tasks by project
- **Query Parameters**:
  - `projectId`: UUID (required)
  - `page`: number (default: 0)
  - `size`: number (default: 20)
- **Responses**:
  - 200: Filtered tasks returned

#### Filter Tasks by Tag
- **Endpoint**: `GET /api/tasks/filter/tag`
- **Description**: Filters tasks by tag
- **Query Parameters**:
  - `tag`: string (required)
  - `page`: number (default: 0)
  - `size`: number (default: 20)
- **Responses**:
  - 200: Filtered tasks returned

#### Create Subtask
- **Endpoint**: `POST /api/tasks/{parentId}/subtasks`
- **Description**: Creates a new subtask for the specified parent task
- **Path Parameters**:
  - `parentId`: UUID (required) - ID of the parent task
- **Request Body**: 
  ```json
  {
    "title": "string",
    "description": "string",
    "status": "TODO" | "IN_PROGRESS" | "IN_REVIEW" | "DONE" | "CANCELLED" | "BLOCKED",
    "priority": "LOW" | "MEDIUM" | "HIGH" | "URGENT",
    "dueDate": "string (ISO-8601)",
    "assigneeId": "UUID"
  }
  ```
- **Responses**:
  - 201: Subtask created successfully
  - 400: Invalid input
  - 404: Parent task not found

#### List Subtasks
- **Endpoint**: `GET /api/tasks/{parentId}/subtasks`
- **Description**: Lists all subtasks for the specified parent task
- **Path Parameters**:
  - `parentId`: UUID (required) - ID of the parent task
- **Responses**:
  - 200: Subtasks retrieved successfully
  - 404: Parent task not found

#### Add Task Dependency
- **Endpoint**: `POST /api/tasks/{taskId}/dependencies/{dependsOnId}`
- **Description**: Adds a dependency between tasks
- **Path Parameters**:
  - `taskId`: UUID (required) - ID of the dependent task
  - `dependsOnId`: UUID (required) - ID of the task it depends on
- **Responses**:
  - 200: Dependency added successfully
  - 400: Invalid dependency
  - 404: Task not found

#### Remove Task Dependency
- **Endpoint**: `DELETE /api/tasks/{taskId}/dependencies/{dependsOnId}`
- **Description**: Removes a dependency between tasks
- **Path Parameters**:
  - `taskId`: UUID (required) - ID of the dependent task
  - `dependsOnId`: UUID (required) - ID of the dependency to remove
- **Responses**:
  - 200: Dependency removed successfully
  - 404: Task or dependency not found

#### List Task Dependencies
- **Endpoint**: `GET /api/tasks/{taskId}/dependencies`
- **Description**: Lists all tasks that the specified task depends on
- **Path Parameters**:
  - `taskId`: UUID (required) - ID of the task
- **Responses**:
  - 200: Dependencies retrieved successfully
  - 404: Task not found

#### Create Task Template
- **Endpoint**: `POST /api/tasks/templates`
- **Description**: Creates a new task template
- **Request Body**: 
  ```json
  {
    "title": "string",
    "description": "string",
    "status": "TODO" | "IN_PROGRESS" | "IN_REVIEW" | "DONE" | "CANCELLED" | "BLOCKED",
    "priority": "LOW" | "MEDIUM" | "HIGH" | "URGENT",
    "dueDate": "string (ISO-8601)",
    "projectId": "UUID",
    "assigneeId": "UUID"
  }
  ```
- **Responses**:
  - 201: Template created successfully
  - 400: Invalid input

#### List Task Templates
- **Endpoint**: `GET /api/tasks/templates`
- **Description**: Lists all task templates with pagination
- **Query Parameters**:
  - `page`: number (default: 0)
  - `size`: number (default: 20)
- **Responses**:
  - 200: Templates retrieved successfully

#### Create Task from Template
- **Endpoint**: `POST /api/tasks/from-template/{templateId}`
- **Description**: Creates a new task from a template with optional overrides
- **Path Parameters**:
  - `templateId`: UUID (required) - ID of the template to use
- **Request Body**: 
  ```json
  {
    "title": "string (optional)",
    "description": "string (optional)",
    "status": "string (optional)",
    "priority": "string (optional)",
    "dueDate": "string (ISO-8601, optional)",
    "assigneeId": "UUID (optional)"
  }
  ```
- **Responses**:
  - 201: Task created successfully
  - 400: Invalid input
  - 404: Template not found

#### Create Task
- **Endpoint**: `POST /api/tasks`
- **Description**: Creates a new task
- **Request Body**: 
  ```json
  {
    "title": "string",
    "description": "string",
    "status": "TODO" | "IN_PROGRESS" | "IN_REVIEW" | "DONE" | "CANCELLED" | "BLOCKED",
    "priority": "LOW" | "MEDIUM" | "HIGH" | "URGENT",
    "dueDate": "string (ISO-8601)",
    "projectId": "UUID",
    "assigneeId": "UUID"
  }
  ```
- **Responses**:
  - 201: Task created successfully
  - 400: Invalid input

#### Get Task by ID
- **Endpoint**: `GET /api/tasks/{id}`
- **Description**: Retrieves a specific task by ID
- **Path Parameters**:
  - `id`: UUID (required)
- **Responses**:
  - 200: Task retrieved successfully
  - 404: Task not found

#### Update Task
- **Endpoint**: `PUT /api/tasks/{id}`
- **Description**: Updates an existing task
- **Path Parameters**:
  - `id`: UUID (required)
- **Request Body**: 
  ```json
  {
    "title": "string",
    "description": "string",
    "status": "TODO" | "IN_PROGRESS" | "IN_REVIEW" | "DONE" | "CANCELLED" | "BLOCKED",
    "priority": "LOW" | "MEDIUM" | "HIGH" | "URGENT",
    "dueDate": "string (ISO-8601)",
    "projectId": "UUID",
    "assigneeId": "UUID"
  }
  ```
- **Responses**:
  - 200: Task updated successfully
  - 400: Invalid input
  - 404: Task not found

#### Delete Task
- **Endpoint**: `DELETE /api/tasks/{id}`
- **Description**: Deletes a task by ID
- **Path Parameters**:
  - `id`: UUID (required)
- **Responses**:
  - 200: Task deleted successfully
  - 404: Task not found

#### Update Task Status
- **Endpoint**: `PATCH /api/tasks/{id}/status`
- **Description**: Updates only the status of a task
- **Path Parameters**:
  - `id`: UUID (required)
- **Query Parameters**:
  - `status`: string (required) - New status value
- **Responses**:
  - 200: Status updated successfully
  - 400: Invalid status
  - 404: Task not found

#### Search Tasks
- **Endpoint**: `GET /api/tasks/search`
- **Description**: Full-text search across task titles and descriptions
- **Query Parameters**:
  - `q`: string (required)
  - `page`: number (default: 0)
  - `size`: number (default: 20)
- **Responses**:
  - 200: Search results returned

#### Filter Tasks by Status
- **Endpoint**: `GET /api/tasks/filter/status`
- **Description**: Filters tasks by status
- **Query Parameters**:
  - `status`: string (required) - Status to filter by
  - `page`: number (default: 0)
  - `size`: number (default: 20)
- **Responses**:
  - 200: Filtered tasks returned

#### Filter Tasks by Priority
- **Endpoint**: `GET /api/tasks/filter/priority`
- **Description**: Filters tasks by priority
- **Query Parameters**:
  - `priority`: string (required) - Priority to filter by
  - `page`: number (default: 0)
  - `size`: number (default: 20)
- **Responses**:
  - 200: Filtered tasks returned

#### Filter Tasks by Assignee
- **Endpoint**: `GET /api/tasks/filter/assignee`
- **Description**: Filters tasks by assignee
- **Query Parameters**:
  - `assigneeId`: UUID (required) - ID of the assignee
  - `page`: number (default: 0)
  - `size`: number (default: 20)
- **Responses**:
  - 200: Filtered tasks returned

#### Filter Tasks by Project
- **Endpoint**: `GET /api/tasks/filter/project`
- **Description**: Filters tasks by project
- **Query Parameters**:
  - `projectId`: UUID (required) - ID of the project
  - `page`: number (default: 0)
  - `size`: number (default: 20)
- **Responses**:
  - 200: Filtered tasks returned

#### Filter Tasks by Tag
- **Endpoint**: `GET /api/tasks/filter/tag`
- **Description**: Filters tasks by tag
- **Query Parameters**:
  - `tag`: string (required) - Tag to filter by
  - `page`: number (default: 0)
  - `size`: number (default: 20)
- **Responses**:
  - 200: Filtered tasks returned

#### Create Subtask
- **Endpoint**: `POST /api/tasks/{parentId}/subtasks`
- **Description**: Creates a new subtask for the specified parent task
- **Path Parameters**:
  - `parentId`: UUID (required) - ID of the parent task
- **Request Body**: 
  ```json
  {
    "title": "string",
    "description": "string",
    "status": "TODO" | "IN_PROGRESS" | "IN_REVIEW" | "DONE" | "CANCELLED" | "BLOCKED",
    "priority": "LOW" | "MEDIUM" | "HIGH" | "URGENT",
    "dueDate": "string (ISO-8601)",
    "assigneeId": "UUID"
  }
  ```
- **Responses**:
  - 201: Subtask created successfully
  - 400: Invalid input
  - 404: Parent task not found

#### List Subtasks
- **Endpoint**: `GET /api/tasks/{parentId}/subtasks`
- **Description**: Lists all subtasks for the specified parent task
- **Path Parameters**:
  - `parentId`: UUID (required) - ID of the parent task
- **Responses**:
  - 200: Subtasks retrieved successfully
  - 404: Parent task not found

### Notifications

#### List Notifications
- **Endpoint**: `GET /api/notifications`
- **Description**: Retrieves all notifications for the currently authenticated user, ordered by creation date (newest first)
- **Query Parameters**:
  - `unreadOnly`: boolean (optional) - If true, returns only unread notifications
  - `limit`: number (optional) - Maximum number of notifications to return
- **Responses**:
  - 200: Notifications retrieved successfully
  - 500: Internal server error

#### Get Notification
- **Endpoint**: `GET /api/notifications/{id}`
- **Description**: Retrieves a specific notification by ID. Users can only access their own notifications.
- **Path Parameters**:
  - `id`: UUID (required) - ID of the notification to retrieve
- **Responses**:
  - 200: Notification retrieved successfully
  - 403: Not authorized to access this notification
  - 404: Notification not found
  - 500: Internal server error

#### Create Notification
- **Endpoint**: `POST /api/notifications`
- **Description**: Creates a new notification. Typically used by the system to notify users of events.
- **Request Body**: 
  ```json
  {
    "userId": "UUID (required) - ID of the user to notify",
    "title": "string (required) - Notification title",
    "message": "string (required) - Notification message",
    "type": "string (required) - Notification type (e.g., 'TASK_ASSIGNED', 'COMMENT_ADDED')",
    "relatedEntityType": "TASK | PROJECT | TEAM | COMMENT (optional) - Type of related entity",
    "relatedEntityId": "UUID (optional) - ID of the related entity"
  }
  ```
- **Responses**:
  - 201: Notification created successfully
  - 400: Invalid input
  - 500: Internal server error

#### Mark Notification as Read
- **Endpoint**: `POST /api/notifications/{id}/read`
- **Description**: Marks a specific notification as read for the current user
- **Path Parameters**:
  - `id`: UUID (required) - ID of the notification to mark as read
- **Responses**:
  - 200: Notification marked as read
  - 403: Not authorized to update this notification
  - 404: Notification not found
  - 500: Internal server error

#### Mark All Notifications as Read
- **Endpoint**: `POST /api/notifications/mark-all-read`
- **Description**: Marks all unread notifications as read for the current user
- **Responses**:
  - 200: All notifications marked as read
  - 500: Internal server error

#### Get Notification Preferences
- **Endpoint**: `GET /api/notifications/preferences`
- **Description**: Retrieves the notification preferences for the current user
- **Responses**:
  - 200: Preferences retrieved successfully
  - 500: Internal server error

#### Update Notification Preferences
- **Endpoint**: `POST /api/notifications/preferences`
- **Description**: Updates the notification preferences for the current user
- **Request Body**: 
  ```json
  {
    "emailEnabled": "boolean (optional) - Whether email notifications are enabled",
    "pushEnabled": "boolean (optional) - Whether push notifications are enabled",
    "inAppEnabled": "boolean (optional) - Whether in-app notifications are enabled",
    "digestFrequency": "string (optional) - Digest frequency (e.g., 'IMMEDIATE', 'DAILY', 'WEEKLY')",
    "mutedUntil": "string (ISO-8601, optional) - Until when notifications are muted"
  }
  ```
- **Responses**:
  - 200: Preferences updated successfully
  - 400: Invalid input
  - 500: Internal server error

#### Get Unread Count
- **Endpoint**: `GET /api/notifications/unread/count`
- **Description**: Gets the count of unread notifications for the current user
- **Responses**:
  - 200: Returns the count of unread notifications
  - 500: Internal server error

#### Delete Notification
- **Endpoint**: `DELETE /api/notifications/{id}`
- **Description**: Deletes a specific notification for the current user
- **Path Parameters**:
  - `id`: UUID (required) - ID of the notification to delete
- **Responses**:
  - 204: Notification deleted successfully
  - 403: Not authorized to delete this notification
  - 404: Notification not found
  - 500: Internal server error

#### Delete All Notifications
- **Endpoint**: `DELETE /api/notifications`
- **Description**: Deletes all notifications for the current user
- **Query Parameters**:
  - `readOnly`: boolean (optional) - If true, deletes only read notifications
- **Responses**:
  - 204: Notifications deleted successfully
  - 500: Internal server error

### Reports

#### Get Productivity Metrics
- **Endpoint**: `GET /api/reports/productivity`
- **Description**: Retrieves productivity metrics for the current user or team over a specified time period
- **Query Parameters**:
  - `startDate`: string (ISO-8601, required) - Start date for the reporting period
  - `endDate`: string (ISO-8601, required) - End date for the reporting period
  - `teamId`: UUID (optional) - If provided, gets metrics for the specified team (admin only)
  - `userId`: UUID (optional) - If provided, gets metrics for the specified user (admin only)
  - `granularity`: string (optional) - Time granularity ('DAILY', 'WEEKLY', 'MONTHLY', 'QUARTERLY', 'YEARLY')
- **Responses**:
  - 200: Metrics retrieved successfully
  - 400: Invalid date range or parameters
  - 403: Not authorized to view these metrics
  - 500: Internal server error

#### Get Project Summary
- **Endpoint**: `GET /api/reports/projects/{projectId}/summary`
- **Description**: Retrieves a comprehensive summary report for a specific project
- **Path Parameters**:
  - `projectId`: UUID (required) - ID of the project to get summary for
- **Query Parameters**:
  - `includeTasks`: boolean (optional, default: true) - Include task statistics
  - `includeTeam`: boolean (optional, default: true) - Include team member statistics
  - `includeTimeline`: boolean (optional, default: true) - Include timeline data
- **Responses**:
  - 200: Project summary retrieved successfully
  - 403: Not authorized to view this project
  - 404: Project not found
  - 500: Internal server error

#### Get Overdue Tasks
- **Endpoint**: `GET /api/reports/overdue-tasks`
- **Description**: Retrieves a paginated list of overdue tasks with filtering options
- **Query Parameters**:
  - `projectId`: UUID (optional) - Filter by project
  - `assigneeId`: UUID (optional) - Filter by assignee
  - `severity`: string (optional) - Filter by severity ('LOW', 'MEDIUM', 'HIGH')
  - `page`: number (optional, default: 0) - Page number (0-based)
  - `size`: number (optional, default: 20) - Page size
  - `sort`: string (optional) - Sort field and direction (e.g., 'dueDate,asc' or 'priority,desc')
- **Responses**:
  - 200: Overdue tasks retrieved successfully
  - 400: Invalid parameters
  - 500: Internal server error

#### Get Team Workload
- **Endpoint**: `GET /api/reports/team-workload`
- **Description**: Retrieves detailed workload metrics for team members
- **Query Parameters**:
  - `teamId`: UUID (required) - ID of the team to analyze
  - `startDate`: string (ISO-8601, required) - Start date of the analysis period
  - `endDate`: string (ISO-8601, required) - End date of the analysis period
  - `includeTasks`: boolean (optional, default: false) - Include detailed task assignments
  - `includeBurnout`: boolean (optional, default: true) - Include burnout risk analysis
- **Responses**:
  - 200: Workload metrics retrieved successfully
  - 400: Invalid parameters
  - 403: Not authorized to view team metrics
  - 500: Internal server error

#### Get Task Completion Trends
- **Endpoint**: `GET /api/reports/task-completion-trends`
- **Description**: Analyzes task completion trends over time
- **Query Parameters**:
  - `teamId`: UUID (optional) - Filter by team
  - `projectId`: UUID (optional) - Filter by project
  - `startDate`: string (ISO-8601, required) - Start date for trend analysis
  - `endDate`: string (ISO-8601, required) - End date for trend analysis
  - `granularity`: string (optional) - Time granularity ('DAILY', 'WEEKLY', 'MONTHLY')
- **Responses**:
  - 200: Trend data retrieved successfully
  - 400: Invalid parameters
  - 500: Internal server error

#### Export Report
- **Endpoint**: `POST /api/reports/export`
- **Description**: Exports report data in the specified format
- **Request Body**:
  ```json
  {
    "reportType": "string (required) - Type of report to export",
    "format": "string (required) - Export format (e.g., 'CSV', 'EXCEL', 'PDF')",
    "filters": {
      "startDate": "string (ISO-8601, optional)",
      "endDate": "string (ISO-8601, optional)",
      "teamId": "UUID (optional)",
      "projectId": "UUID (optional)",
      "userId": "UUID (optional)"
    },
    "includeCharts": "boolean (optional, default: true) - Include visual charts in export"
  }
  ```
- **Responses**:
  - 200: Report exported successfully (returns file)
  - 400: Invalid parameters
  - 500: Internal server error

#### Get Report Templates
- **Endpoint**: `GET /api/reports/templates`
- **Description**: Retrieves available report templates
- **Query Parameters**:
  - `type`: string (optional) - Filter by report type
- **Responses**:
  - 200: Templates retrieved successfully
  - 500: Internal server error

#### Schedule Report
- **Endpoint**: `POST /api/reports/schedule`
- **Description**: Schedules a recurring report
- **Request Body**:
  ```json
  {
    "name": "string (required) - Name for the scheduled report",
    "reportType": "string (required) - Type of report to schedule",
    "frequency": "string (required) - Frequency ('DAILY', 'WEEKLY', 'MONTHLY')",
    "recipients": ["string (email addresses)"],
    "format": "string (required) - Export format",
    "filters": {
      "startDate": "string (ISO-8601, optional)",
      "endDate": "string (ISO-8601, optional)",
      "teamId": "UUID (optional)",
      "projectId": "UUID (optional)"
    },
    "enabled": "boolean (optional, default: true)"
  }
  ```
- **Responses**:
  - 201: Report scheduled successfully
  - 400: Invalid parameters
  - 500: Internal server error

### Projects

#### List Projects
- **Endpoint**: `GET /api/projects`
- **Description**: Retrieves a paginated and filterable list of projects
- **Query Parameters**:
  - `page`: number (optional, default: 0) - Page number (0-based)
  - `size`: number (optional, default: 20, max: 100) - Number of items per page
  - `status`: string (optional) - Filter by status (comma-separated for multiple values)
  - `teamId`: UUID (optional) - Filter by team ID
  - `memberId`: UUID (optional) - Filter projects where user is a member
  - `isPublic`: boolean (optional) - Filter by public/private status
  - `tag`: string (optional) - Filter by project tag
  - `q`: string (optional) - Search term for project name/description
  - `sort`: string (optional) - Sort field and direction (e.g., 'name,asc' or 'createdAt,desc')
- **Responses**:
  - 200: Projects retrieved successfully
  - 400: Invalid query parameters
  - 500: Internal server error

#### Create Project
- **Endpoint**: `POST /api/projects`
- **Description**: Creates a new project with the specified details
- **Request Body**: 
  ```json
  {
    "name": "string (required, min: 3, max: 100) - Project name",
    "description": "string (optional, max: 1000) - Project description",
    "startDate": "string (ISO-8601, optional) - Project start date",
    "endDate": "string (ISO-8601, optional) - Project end date",
    "status": "PLANNING | IN_PROGRESS | ON_HOLD | COMPLETED | CANCELLED (optional, default: PLANNING)",
    "teamId": "UUID (optional) - ID of the team this project belongs to",
    "tags": ["string"] (optional) - Project tags for categorization,
    "isPublic": "boolean (optional, default: false) - Whether the project is visible to all users",
    "settings": {
      "allowGuestComments": "boolean (optional, default: false)",
      "enableTimeTracking": "boolean (optional, default: true)",
      "defaultView": "BOARD | LIST | CALENDAR | TIMELINE (optional, default: BOARD)"
    }
  }
  ```
- **Responses**:
  - 201: Project created successfully
  - 400: Invalid input data
  - 403: Not authorized to create projects
  - 404: Referenced team not found
  - 500: Internal server error

#### Get Project
- **Endpoint**: `GET /api/projects/{id}`
- **Description**: Retrieves detailed information about a specific project
- **Path Parameters**:
  - `id`: UUID (required) - ID of the project to retrieve
- **Query Parameters**:
  - `includeMembers`: boolean (optional, default: true) - Include project members
  - `includeStats`: boolean (optional, default: true) - Include project statistics
  - `includeRecentActivity`: boolean (optional, default: true) - Include recent activity
- **Responses**:
  - 200: Project retrieved successfully
  - 403: Not authorized to view this project
  - 404: Project not found
  - 500: Internal server error

#### Update Project
- **Endpoint**: `PUT /api/projects/{id}`
- **Description**: Updates project details. Only project managers and admins can update projects.
- **Path Parameters**:
  - `id`: UUID (required) - ID of the project to update
- **Request Body**: 
  ```json
  {
    "name": "string (optional, min: 3, max: 100)",
    "description": "string (optional, max: 1000)",
    "startDate": "string (ISO-8601, optional)",
    "endDate": "string (ISO-8601, optional)",
    "status": "PLANNING | IN_PROGRESS | ON_HOLD | COMPLETED | CANCELLED (optional)",
    "teamId": "UUID (optional) - Transfer project to another team",
    "tags": ["string"] (optional) - Replace all tags,
    "isPublic": "boolean (optional) - Update project visibility",
    "settings": {
      "allowGuestComments": "boolean (optional)",
      "enableTimeTracking": "boolean (optional)",
      "defaultView": "BOARD | LIST | CALENDAR | TIMELINE (optional)"
    }
  }
  ```
- **Responses**:
  - 200: Project updated successfully
  - 400: Invalid input data
  - 403: Not authorized to update this project
  - 404: Project or team not found
  - 500: Internal server error

#### Delete Project
- **Endpoint**: `DELETE /api/projects/{id}`
- **Description**: Deletes a project and all associated resources (tasks, comments, etc.)
- **Path Parameters**:
  - `id`: UUID (required) - ID of the project to delete
- **Query Parameters**:
  - `force`: boolean (optional, default: false) - Skip confirmation prompts
- **Responses**:
  - 204: Project deleted successfully
  - 403: Not authorized to delete this project
  - 404: Project not found
  - 500: Internal server error

#### List Project Members
- **Endpoint**: `GET /api/projects/{id}/members`
- **Description**: Retrieves all members of a project with their roles and membership details
- **Path Parameters**:
  - `id`: UUID (required) - ID of the project
- **Query Parameters**:
  - `role`: string (optional) - Filter by role (e.g., 'MANAGER', 'MEMBER')
  - `includeDetails`: boolean (optional, default: false) - Include user details
- **Responses**:
  - 200: Members retrieved successfully
  - 403: Not authorized to view project members
  - 404: Project not found
  - 500: Internal server error

#### Add Project Member
- **Endpoint**: `POST /api/projects/{id}/members`
- **Description**: Adds a user as a member to the project with the specified role
- **Path Parameters**:
  - `id`: UUID (required) - ID of the project
- **Request Body**:
  ```json
  {
    "userId": "UUID (required) - ID of the user to add",
    "role": "MEMBER | MANAGER (required) - Role in the project",
    "notifyUser": "boolean (optional, default: true) - Whether to notify the user"
  }
  ```
- **Responses**:
  - 201: Member added successfully
  - 400: Invalid input
  - 403: Not authorized to add members
  - 404: Project or user not found
  - 409: User is already a member
  - 500: Internal server error

#### Update Project Member Role
- **Endpoint**: `PUT /api/projects/{projectId}/members/{userId}`
- **Description**: Updates the role of a project member
- **Path Parameters**:
  - `projectId`: UUID (required) - ID of the project
  - `userId`: UUID (required) - ID of the user to update
- **Request Body**:
  ```json
  {
    "role": "MEMBER | MANAGER (required) - New role"
  }
  ```
- **Responses**:
  - 200: Member role updated successfully
  - 400: Invalid input
  - 403: Not authorized to update member roles
  - 404: Project or user not found
  - 409: Cannot modify last manager
  - 500: Internal server error

#### Remove Project Member
- **Endpoint**: `DELETE /api/projects/{projectId}/members/{userId}`
- **Description**: Removes a user from the project members
- **Path Parameters**:
  - `projectId`: UUID (required) - ID of the project
  - `userId`: UUID (required) - ID of the user to remove
- **Query Parameters**:
  - `notifyUser`: boolean (optional, default: true) - Whether to notify the user
- **Responses**:
  - 204: Member removed successfully
  - 403: Not authorized to remove members
  - 404: Project or user not found
  - 409: Cannot remove last manager
  - 500: Internal server error

#### Get Project Statistics
- **Endpoint**: `GET /api/projects/{id}/statistics`
- **Description**: Retrieves detailed statistics about the project
- **Path Parameters**:
  - `id`: UUID (required) - ID of the project
- **Query Parameters**:
  - `timeRange`: string (optional) - Time range for statistics (e.g., '7d', '30d', '90d')
- **Responses**:
  - 200: Statistics retrieved successfully
  - 403: Not authorized to view project statistics
  - 404: Project not found
  - 500: Internal server error

#### Get Project Activity
- **Endpoint**: `GET /api/projects/{id}/activity`
- **Description**: Retrieves recent activity for the project
- **Path Parameters**:
  - `id`: UUID (required) - ID of the project
- **Query Parameters**:
  - `page`: number (optional, default: 0) - Page number
  - `size`: number (optional, default: 20) - Page size
  - `types`: string (optional) - Filter by activity types (comma-separated)
- **Responses**:
  - 200: Activity retrieved successfully
  - 403: Not authorized to view project activity
  - 404: Project not found
  - 500: Internal server error

### Task Comments

#### Add Comment
- **Endpoint**: `POST /api/tasks/{taskId}/comments`
- **Description**: Adds a comment to a task. The authenticated user will be set as the comment author.
- **Path Parameters**:
  - `taskId`: UUID (required) - ID of the task to comment on
- **Request Body**:
  ```json
  {
    "content": "string (required)"
  }
  ```
- **Responses**:
  - 201: Comment added successfully
  - 400: Invalid input
  - 403: Not authorized to comment on this task
  - 404: Task not found

#### List Comments
- **Endpoint**: `GET /api/tasks/{taskId}/comments`
- **Description**: Retrieves all comments for a specific task, ordered by creation date (newest first)
- **Path Parameters**:
  - `taskId`: UUID (required) - ID of the task
- **Query Parameters**:
  - `page`: number (default: 0)
  - `size`: number (default: 20)
- **Responses**:
  - 200: Comments retrieved successfully
  - 404: Task not found

#### Update Comment
- **Endpoint**: `PUT /api/tasks/{taskId}/comments/{commentId}`
- **Description**: Updates a comment
- **Path Parameters**:
  - `taskId`: UUID (required)
  - `commentId`: UUID (required)
- **Request Body**: 
  ```json
  {
    "content": "string"
  }
  ```
- **Responses**:
  - 200: Comment updated successfully
  - 403: Not authorized to update this comment
  - 404: Comment not found

#### Delete Comment
- **Endpoint**: `DELETE /api/tasks/{taskId}/comments/{commentId}`
- **Description**: Deletes a comment
- **Path Parameters**:
  - `taskId`: UUID (required)
  - `commentId`: UUID (required)
- **Responses**:
  - 200: Comment deleted successfully
  - 403: Not authorized to delete this comment
  - 404: Comment not found

### Teams

#### Create Team
- **Endpoint**: `POST /api/teams`
- **Description**: Creates a new team with the specified members and settings
- **Request Body**: 
  ```json
  {
    "name": "string (required, min: 3, max: 100) - Team name",
    "description": "string (optional, max: 1000) - Team description",
    "memberIds": ["UUID"] (optional) - Initial team members (excluding the creator),
    "isPrivate": "boolean (optional, default: false) - Whether the team is private",
    "settings": {
      "joinPolicy": "INVITE_ONLY | REQUEST | OPEN (optional, default: INVITE_ONLY)",
      "defaultRole": "MEMBER | CONTRIBUTOR | VIEWER (optional, default: MEMBER)",
      "allowExternalSharing": "boolean (optional, default: false)"
    }
  }
  ```
- **Responses**:
  - 201: Team created successfully
  - 400: Invalid input data
  - 403: Not authorized to create teams
  - 409: Team with this name already exists
  - 500: Internal server error

#### List Teams
- **Endpoint**: `GET /api/teams`
- **Description**: Retrieves a paginated and filterable list of teams
- **Query Parameters**:
  - `page`: number (optional, default: 0) - Page number (0-based)
  - `size`: number (optional, default: 20, max: 100) - Number of items per page
  - `memberId`: UUID (optional) - Filter teams where user is a member
  - `isPrivate`: boolean (optional) - Filter by privacy setting
  - `q`: string (optional) - Search term for team name/description
  - `sort`: string (optional) - Sort field and direction (e.g., 'name,asc' or 'createdAt,desc')
- **Responses**:
  - 200: Teams retrieved successfully
  - 400: Invalid query parameters
  - 500: Internal server error

#### Get Team
- **Endpoint**: `GET /api/teams/{id}`
- **Description**: Retrieves detailed information about a specific team
- **Path Parameters**:
  - `id`: UUID (required) - ID of the team to retrieve
- **Query Parameters**:
  - `includeMembers`: boolean (optional, default: true) - Include team members
  - `includeProjects`: boolean (optional, default: false) - Include team projects
  - `includeStats`: boolean (optional, default: true) - Include team statistics
- **Responses**:
  - 200: Team retrieved successfully
  - 403: Not authorized to view this team
  - 404: Team not found
  - 500: Internal server error

#### Update Team
- **Endpoint**: `PUT /api/teams/{id}`
- **Description**: Updates team details. Only team admins can update teams.
- **Path Parameters**:
  - `id`: UUID (required) - ID of the team to update
- **Request Body**: 
  ```json
  {
    "name": "string (optional, min: 3, max: 100)",
    "description": "string (optional, max: 1000)",
    "isPrivate": "boolean (optional) - Update team privacy",
    "settings": {
      "joinPolicy": "INVITE_ONLY | REQUEST | OPEN (optional)",
      "defaultRole": "MEMBER | CONTRIBUTOR | VIEWER (optional)",
      "allowExternalSharing": "boolean (optional)"
    }
  }
  ```
- **Responses**:
  - 200: Team updated successfully
  - 400: Invalid input data
  - 403: Not authorized to update this team
  - 404: Team not found
  - 409: Team with this name already exists
  - 500: Internal server error

#### Delete Team
- **Endpoint**: `DELETE /api/teams/{id}`
- **Description**: Deletes a team and all associated resources (projects, memberships, etc.)
- **Path Parameters**:
  - `id`: UUID (required) - ID of the team to delete
- **Query Parameters**:
  - `force`: boolean (optional, default: false) - Skip confirmation prompts
- **Responses**:
  - 204: Team deleted successfully
  - 403: Not authorized to delete this team
  - 404: Team not found
  - 500: Internal server error

#### List Team Members
- **Endpoint**: `GET /api/teams/{id}/members`
- **Description**: Retrieves all members of a team with their roles and membership details
- **Path Parameters**:
  - `id`: UUID (required) - ID of the team
- **Query Parameters**:
  - `role`: string (optional) - Filter by role (e.g., 'ADMIN', 'MEMBER')
  - `status`: string (optional) - Filter by status (e.g., 'ACTIVE', 'PENDING')
  - `includeDetails`: boolean (optional, default: true) - Include user details
- **Responses**:
  - 200: Members retrieved successfully
  - 403: Not authorized to view team members
  - 404: Team not found
  - 500: Internal server error

#### Add Team Member
- **Endpoint**: `POST /api/teams/{id}/members`
- **Description**: Adds a user to the team with the specified role
- **Path Parameters**:
  - `id`: UUID (required) - ID of the team
- **Request Body**:
  ```json
  {
    "userId": "UUID (required) - ID of the user to add",
    "role": "ADMIN | MEMBER | CONTRIBUTOR | VIEWER (required) - Role in the team",
    "notifyUser": "boolean (optional, default: true) - Whether to notify the user"
  }
  ```
- **Responses**:
  - 201: Member added successfully
  - 400: Invalid input
  - 403: Not authorized to add members
  - 404: Team or user not found
  - 409: User is already a member
  - 500: Internal server error

#### Update Team Member Role
- **Endpoint**: `PUT /api/teams/{teamId}/members/{userId}`
- **Description**: Updates the role of a team member
- **Path Parameters**:
  - `teamId`: UUID (required) - ID of the team
  - `userId`: UUID (required) - ID of the user to update
- **Request Body**:
  ```json
  {
    "role": "ADMIN | MEMBER | CONTRIBUTOR | VIEWER (required) - New role"
  }
  ```
- **Responses**:
  - 200: Member role updated successfully
  - 400: Invalid input
  - 403: Not authorized to update member roles
  - 404: Team or user not found
  - 409: Cannot modify last admin
  - 500: Internal server error

#### Remove Team Member
- **Endpoint**: `DELETE /api/teams/{teamId}/members/{userId}`
- **Description**: Removes a user from the team
- **Path Parameters**:
  - `teamId`: UUID (required) - ID of the team
  - `userId`: UUID (required) - ID of the user to remove
- **Query Parameters**:
  - `notifyUser`: boolean (optional, default: true) - Whether to notify the user
- **Responses**:
  - 204: Member removed successfully
  - 403: Not authorized to remove members or cannot remove last admin
  - 404: Team or user not found
  - 500: Internal server error

#### Request to Join Team
- **Endpoint**: `POST /api/teams/{id}/join-requests`
- **Description**: Requests to join a team (for teams with REQUEST join policy)
- **Path Parameters**:
  - `id`: UUID (required) - ID of the team
- **Request Body**:
  ```json
  {
    "message": "string (optional) - Optional message to team admins"
  }
  ```
- **Responses**:
  - 201: Join request submitted successfully
  - 400: Invalid request
  - 403: Not allowed to request to join this team
  - 404: Team not found
  - 409: Already a member or request pending
  - 500: Internal server error

#### Get Team Statistics
- **Endpoint**: `GET /api/teams/{id}/statistics`
- **Description**: Retrieves detailed statistics about the team
- **Path Parameters**:
  - `id`: UUID (required) - ID of the team
- **Query Parameters**:
  - `timeRange`: string (optional) - Time range for statistics (e.g., '7d', '30d', '90d')
- **Responses**:
  - 200: Statistics retrieved successfully
  - 403: Not authorized to view team statistics
  - 404: Team not found
  - 500: Internal server error

### Users (Admin Only)

#### List Users
- **Endpoint**: `GET /api/users`
- **Description**: Retrieves a paginated and filterable list of users (admin only)
- **Query Parameters**:
  - `page`: number (optional, default: 0) - Page number (0-based)
  - `size`: number (optional, default: 20, max: 100) - Number of items per page
  - `q`: string (optional) - Search term for username, email, or display name
  - `role`: string (optional) - Filter by role (e.g., 'ADMIN', 'USER')
  - `status`: string (optional) - Filter by status (e.g., 'ACTIVE', 'INACTIVE', 'PENDING')
  - `sort`: string (optional) - Sort field and direction (e.g., 'username,asc' or 'createdAt,desc')
  - `includeDeleted`: boolean (optional, default: false) - Include soft-deleted users
- **Responses**:
  - 200: Users retrieved successfully
  - 400: Invalid query parameters
  - 403: Forbidden (requires admin role)
  - 500: Internal server error

#### Get User
- **Endpoint**: `GET /api/users/{id}`
- **Description**: Retrieves detailed information about a specific user (admin only)
- **Path Parameters**:
  - `id`: UUID (required) - ID of the user to retrieve
- **Query Parameters**:
  - `includeTeams`: boolean (optional, default: true) - Include team memberships
  - `includeProjects`: boolean (optional, default: true) - Include project memberships
  - `includeStats`: boolean (optional, default: true) - Include user statistics
- **Responses**:
  - 200: User retrieved successfully
  - 403: Forbidden (requires admin role)
  - 404: User not found
  - 500: Internal server error

#### Create User
- **Endpoint**: `POST /api/users`
- **Description**: Creates a new user account (admin only)
- **Request Body**: 
  ```json
  {
    "username": "string (required, min: 3, max: 50, unique) - Username",
    "email": "string (required, email format) - User's email address",
    "password": "string (required, min: 8) - Password (will be hashed)",
    "firstName": "string (optional, max: 50) - First name",
    "lastName": "string (optional, max: 50) - Last name",
    "role": "ADMIN | USER (required) - User role",
    "status": "ACTIVE | INACTIVE | PENDING (optional, default: ACTIVE)",
    "timezone": "string (optional, default: 'UTC') - User's timezone",
    "locale": "string (optional, default: 'en-US') - User's locale",
    "profileImageUrl": "string (optional) - URL to profile image",
    "department": "string (optional) - Department name",
    "title": "string (optional) - Job title",
    "phoneNumber": "string (optional) - Contact number",
    "sendWelcomeEmail": "boolean (optional, default: true) - Send welcome email"
  }
  ```
- **Responses**:
  - 201: User created successfully
  - 400: Invalid input data
  - 403: Forbidden (requires admin role)
  - 409: Username or email already exists
  - 500: Internal server error

#### Update User
- **Endpoint**: `PUT /api/users/{id}`
- **Description**: Updates an existing user's information (admin only)
- **Path Parameters**:
  - `id`: UUID (required) - ID of the user to update
- **Request Body**: 
  ```json
  {
    "username": "string (optional, min: 3, max: 50, unique)",
    "email": "string (optional, email format)",
    "password": "string (optional, min: 8) - Leave empty to keep current password",
    "firstName": "string (optional, max: 50)",
    "lastName": "string (optional, max: 50)",
    "role": "ADMIN | USER (optional)",
    "status": "ACTIVE | INACTIVE | PENDING (optional)",
    "timezone": "string (optional)",
    "locale": "string (optional)",
    "profileImageUrl": "string (optional)",
    "department": "string (optional)",
    "title": "string (optional)",
    "phoneNumber": "string (optional)",
    "forcePasswordChange": "boolean (optional) - Require password change on next login"
  }
  ```
- **Responses**:
  - 200: User updated successfully
  - 400: Invalid input data
  - 403: Forbidden (requires admin role)
  - 404: User not found
  - 409: Username or email already in use
  - 500: Internal server error

#### Delete User
- **Endpoint**: `DELETE /api/users/{id}`
- **Description**: Soft-deletes a user account (admin only). The user will be marked as inactive but their data will be preserved.
- **Path Parameters**:
  - `id`: UUID (required) - ID of the user to delete
- **Query Parameters**:
  - `transferOwnedResourcesTo`: UUID (optional) - User ID to transfer owned resources to
  - `notifyUser`: boolean (optional, default: true) - Whether to notify the user
  - `deletePermanently`: boolean (optional, default: false) - Permanently delete user (irreversible)
- **Responses**:
  - 204: User deleted successfully
  - 400: Invalid request (e.g., trying to delete last admin)
  - 403: Forbidden (requires admin role)
  - 404: User not found
  - 500: Internal server error

#### Get User Activity
- **Endpoint**: `GET /api/users/{id}/activity`
- **Description**: Retrieves recent activity for a specific user (admin only)
- **Path Parameters**:
  - `id`: UUID (required) - ID of the user
- **Query Parameters**:
  - `page`: number (optional, default: 0) - Page number
  - `size`: number (optional, default: 20) - Page size
  - `types`: string (optional) - Filter by activity types (comma-separated)
  - `startDate`: string (ISO-8601, optional) - Filter by minimum date
  - `endDate`: string (ISO-8601, optional) - Filter by maximum date
- **Responses**:
  - 200: Activity retrieved successfully
  - 403: Forbidden (requires admin role)
  - 404: User not found
  - 500: Internal server error

#### Get User Statistics
- **Endpoint**: `GET /api/users/{id}/statistics`
- **Description**: Retrieves statistics about a user's activity and contributions (admin only)
- **Path Parameters**:
  - `id`: UUID (required) - ID of the user
- **Query Parameters**:
  - `timeRange`: string (optional) - Time range for statistics (e.g., '7d', '30d', '90d')
- **Responses**:
  - 200: Statistics retrieved successfully
  - 403: Forbidden (requires admin role)
  - 404: User not found
  - 500: Internal server error

#### Impersonate User
- **Endpoint**: `POST /api/users/{id}/impersonate`
- **Description**: Generates an impersonation token for a user (super admin only)
- **Path Parameters**:
  - `id`: UUID (required) - ID of the user to impersonate
- **Responses**:
  - 200: Returns impersonation token
  - 403: Forbidden (requires super admin role)
  - 404: User not found
  - 500: Internal server error

#### Bulk Import Users
- **Endpoint**: `POST /api/users/import`
- **Description**: Imports multiple users from a CSV file (admin only)
- **Request Body**:
  - `file`: File - CSV file containing user data
  - `sendWelcomeEmails`: boolean (optional, default: true) - Send welcome emails to new users
  - `notifyOnCompletion`: boolean (optional, default: true) - Send notification when import is complete
- **Responses**:
  - 202: Import started successfully (returns job ID)
  - 400: Invalid file format
  - 403: Forbidden (requires admin role)
  - 500: Internal server error

#### Get User Import Status
- **Endpoint**: `GET /api/users/import/{jobId}`
- **Description**: Gets the status of a user import job (admin only)
- **Path Parameters**:
  - `jobId`: string (required) - ID of the import job
- **Responses**:
  - 200: Import status retrieved successfully
  - 403: Forbidden (requires admin role)
  - 404: Import job not found
  - 500: Internal server error

## Data Types

### Task Status
- `TODO` - Task has been created but not started
- `IN_PROGRESS` - Task is currently being worked on
- `IN_REVIEW` - Task is under review
- `DONE` - Task has been completed
- `CANCELLED` - Task has been cancelled
- `BLOCKED` - Task is blocked by another task

### Priority
- `LOW` - Low priority
- `MEDIUM` - Medium priority
- `HIGH` - High priority
- `URGENT` - Urgent priority

### Project Status
- `PLANNING` - Project is in planning phase
- `IN_PROGRESS` - Project is currently active
- `ON_HOLD` - Project is on hold
- `COMPLETED` - Project has been completed
- `CANCELLED` - Project has been cancelled
