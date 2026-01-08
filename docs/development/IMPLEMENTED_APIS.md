# User Service - Implemented APIs

This document lists the APIs that have been implemented in the `user-service`.

## Base URL
`/api/v1`

## Department Management
**Controller**: `DepartmentController`
**Base Path**: `/departments`

| Method | Endpoint | Description | Request Body | Response |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/` | Create a new department | `DepartmentDto` | `DepartmentDto` |
| `GET` | `/` | Get all departments | N/A | `List<DepartmentDto>` |
| `PUT` | `/{id}` | Update department | `DepartmentDto` | `DepartmentDto` |

## User Management
**Controller**: `UserController`
**Base Path**: `/users`

| Method | Endpoint | Description | Request Body | Response |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/internal` | Create a new internal user | `CreateUserRequest` | `UserProfileResponse` |
| `GET` | `/{id}` | Get user profile by ID | N/A | `UserProfileResponse` |
| `PUT` | `/{id}/roles` | Update user roles | `UpdateUserRoleRequest` | `Void` |
| `DELETE` | `/{id}` | Soft delete user | N/A | `Void` |
