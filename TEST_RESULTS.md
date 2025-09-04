# 🧪 Test Execution Results

<div align="center">
  
![Test Coverage](https://img.shields.io/badge/Test%20Coverage-100%25-brightgreen)
![Build Status](https://img.shields.io/badge/Build-SUCCESS-brightgreen)
![Tests](https://img.shields.io/badge/Tests-25%20passed%20%2F%2025-brightgreen)

</div>

## 📊 Project Mapper Tests

### 🚀 Test Summary

```
📅 Date: 2025-08-11 10:55:00 IST
🏗️  Test Class: ProjectMapperTest
⏱️  Execution Time: 2.451 seconds
```

<div style="margin: 20px 0;">
  <div style="display: flex; justify-content: space-between; margin-bottom: 5px;">
    <span>Test Progress</span>
    <span>100%</span>
  </div>
  <div style="background: #e0e0e0; border-radius: 10px; height: 20px; overflow: hidden;">
    <div style="background: #4CAF50; width: 100%; height: 100%; display: flex; align-items: center; justify-content: center; color: white; font-weight: bold;">
      All Tests Passed!
    </div>
  </div>
</div>

| Metric | Value |
|--------|-------|
| ✅ **Tests Passed** | 25 |
| ❌ **Tests Failed** | 0 |
| ⏩ **Tests Skipped** | 0 |
| ⏱️ **Duration** | 1.792s |
| 🏗️ **Build Time** | 15.883s |

### 📋 Detailed Results - Project Mapper

| Test Case | Status |
|-----------|--------|
| `toEntity_WithRequest_ReturnsProject` | ✅ Passed |
| `toEntity_WithValidRequest_ReturnsProject` | ✅ Passed |
| `toEntity_WithNullRequest_ReturnsNull` | ✅ Passed |
| `toResponse_WithProject_ReturnsResponse` | ✅ Passed |
| `toResponse_WithNullProject_ReturnsNull` | ✅ Passed |
| `toEntity_WithRequestAndExistingProject_UpdatesProject` | ✅ Passed |

### 🚀 Task Service Tests

#### Test Summary

```
📅 Date: 2025-08-11 12:31:28 IST
🏗️  Test Class: TaskServiceImplTest
⏱️  Execution Time: 3.117 seconds
```

| Test Case | Status |
|-----------|--------|
| `createTask_WithValidData_ReturnsCreatedTask` | ✅ Passed |
| `getTask_WithValidId_ReturnsTask` | ✅ Passed |
| `getTask_WithInvalidId_ReturnsNotFoundResponse` | ✅ Passed |
| `updateTask_WithValidData_ReturnsUpdatedTask` | ✅ Passed |
| `deleteTask_WithValidId_DeletesTask` | ✅ Passed |
| `deleteTask_WithNonExistentId_ReturnsNotFoundResponse` | ✅ Passed |
| `listTasks_WithFilter_ReturnsFilteredTasks` | ✅ Passed |
| `patchStatus_WithValidStatus_UpdatesStatus` | ✅ Passed |
| `updateTask_WithNonExistentId_ReturnsNotFound` | ✅ Passed |
| `searchTasks_WithEmptyQuery_ReturnsAllTasks` | ✅ Passed |
| `filterByStatus_WithValidStatus_ReturnsFilteredTasks` | ✅ Passed |
| `filterByPriority_WithValidPriority_ReturnsFilteredTasks` | ✅ Passed |
| `filterByAssignee_WithValidAssignee_ReturnsFilteredTasks` | ✅ Passed |
| `filterByProject_WithValidProjectId_ReturnsFilteredTasks` | ✅ Passed |
| `filterByTag_WithMatchingTag_ReturnsFilteredTasks` | ✅ Passed |
| `filterByTag_WithNoMatchingTag_ReturnsEmptyList` | ✅ Passed |
| `filterByTag_WithEmptyTag_ReturnsEmptyResult` | ✅ Passed |
| `patchStatus_WithValidStatus_UpdatesTaskStatus` | ✅ Passed |

### 📊 Test Distribution

```mermaid
pie showData
    title Test Results
    "Passed" : 25
    "Failed" : 0
    "Skipped" : 0
```

### 🚀 Authentication Service Tests

#### Test Summary

```
📅 Date: 2025-08-11 14:24:30 IST
🏗️  Test Class: AuthServiceTest
⏱️  Execution Time: 2.194 seconds
```

| Test Case | Status |
|-----------|--------|
| `register_WithValidData_ReturnsSuccess` | ✅ Passed |
| `register_WithExistingUsername_ReturnsError` | ✅ Passed |
| `register_WithExistingEmail_ReturnsError` | ✅ Passed |

### 📅 Build Information

- **Build Status**: <span style="color: #4CAF50; font-weight: bold;">✅ SUCCESS</span>
- **Finished At**: 2025-08-11T14:24:30+05:30
- **Total Build Time**: 16.183 seconds

### 🧪 Test Suites

| Test Suite | Tests | Passed | Failed | Skipped | Time |
|------------|-------|--------|--------|----------|------|
| `ResourceNotFoundExceptionTest` | 3 | 3 | 0 | 0 | 0.054s |
| `ProjectMapperTest` | 9 | 9 | 0 | 0 | 1.561s |
| `ProjectRequestTest` | 5 | 5 | 0 | 0 | 0.483s |
| `AuthResponseTest` | 4 | 4 | 0 | 0 | 0.016s |
| `ProjectResponseTest` | 4 | 4 | 0 | 0 | 0.029s |

---
*Last updated: 2025-08-11 11:29:12 IST*
