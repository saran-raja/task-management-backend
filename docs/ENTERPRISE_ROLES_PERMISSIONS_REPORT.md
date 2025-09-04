# Enterprise-Level Roles and Permissions: Current State & Recommendations

## 1. Current State (as implemented)

### Roles
- **Role Entity**: Each user can have one or more roles.
- **Predefined Roles** (from code and comments):
  - `ADMIN`
  - `PROJECT_MANAGER`
  - `TEAM_MEMBER`
  - `GUEST`

### Permissions and Access Control
- **Global Security**
  - `/api/auth/**`, `/swagger-ui/**`, etc.: Public
  - `/api/users/profile`: Authenticated
  - `/api/users/**`: `ADMIN` only
  - All other endpoints: Authenticated
- **Method-Level Security**
  - User management endpoints (`UserController`) require `ADMIN` role via `@PreAuthorize("hasRole('ADMIN')")`.
  - Notification and some service logic check user ownership (ID match) for resource access.
- **No evidence of fine-grained (resource-specific) or custom permission checks for projects, teams, or tasks.**
- **JWT tokens** encode user roles/authorities for access decisions.

## 2. Enterprise-Level Requirements (What Needs to be Done)

### A. Role Hierarchy (Recommended)
- Define a clear role hierarchy, e.g.:
  - `ADMIN` (all permissions)
  - `PROJECT_MANAGER` (manage projects, assign tasks, manage team members within projects)
  - `TEAM_LEAD` (manage tasks, limited project/team management)
  - `TEAM_MEMBER` (work on assigned tasks, comment, upload files)
  - `GUEST` (read-only access)

### B. Permission Model
- Move from role-only to **role + permission** model (RBAC or ABAC):
  - Define permissions (e.g., `PROJECT_CREATE`, `PROJECT_EDIT`, `TASK_ASSIGN`, `TEAM_MANAGE`, `REPORT_VIEW`, etc.).
  - Assign permissions to roles (in DB or config).
  - Check permissions in controllers/services using `@PreAuthorize("hasAuthority('PERMISSION')")`.

### C. Resource-Level Access Control
- Implement checks so users can only access/modify resources they own or are assigned to.
  - Example: Only project managers/team leads can edit their own projects/teams.
  - Use `@PreAuthorize` with SpEL for object-level security.

### D. Auditing & Delegation
- Add auditing (who did what, when) for sensitive actions.
- Allow temporary role delegation (e.g., team lead delegates to another member).

### E. API & UI Exposure
- Expose user roles and permissions in the user profile API for frontend use.
- UI should hide/disable actions the user lacks permission for.

## 3. Implementation Steps

1. **Database Changes**
   - Add `Permission` entity/table.
   - Create `role_permissions` join table.
   - Seed DB with enterprise roles and permissions.
2. **Backend Logic**
   - Update user-role-permission logic in authentication and JWT token generation.
   - Refactor controllers/services to check permissions, not just roles.
   - Add resource-level checks (project/team/task ownership).
3. **Frontend**
   - Fetch and use roles/permissions to control UI access.
   - Show/hide actions based on permissions.
4. **Testing & Auditing**
   - Add tests for all permission scenarios.
   - Implement audit logging for sensitive actions.

## 4. Summary Table

| Role             | Example Permissions                                 |
|------------------|----------------------------------------------------|
| ADMIN            | ALL                                                 |
| PROJECT_MANAGER  | PROJECT_CREATE, PROJECT_EDIT, TASK_ASSIGN, TEAM_MANAGE |
| TEAM_LEAD        | TASK_ASSIGN, TASK_EDIT, TEAM_VIEW                   |
| TEAM_MEMBER      | TASK_VIEW, TASK_COMMENT, FILE_UPLOAD                |
| GUEST            | PROJECT_VIEW, TASK_VIEW                             |

---

## 5. Next Steps
- Design and implement `Permission` entity and mapping.
- Update security config and controllers for permission checks.
- Migrate existing roles to new model.
- Update frontend to consume new roles/permissions API.

---

*This report reflects the current backend state and a roadmap for enterprise-grade roles and permissions.*
