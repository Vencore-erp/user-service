# User Service API Specification

This document details the API endpoints for the User Service, based on `USE_CASES.md`.

## 1. User Management (Admin)

### 1.1 Create Internal User
*Maps to: **UC-ADM-001 Buat User Internal***
- **Endpoint:** `POST /users/internal`
- **Description:** Create a new internal user (Staff, Manager, etc.). Triggers activation email.
- **Request Body:**
  ```json
  {
    "fullName": "John Doe",
    "email": "john.doe@bank-xyz.com",
    "departmentId": "dept-001",
    "jobTitle": "Procurement Staff",
    "initialRoles": ["OPERATOR"]
  }
  ```
- **Response (201 Created):**
  ```json
  {
    "id": "u-123",
    "status": "PENDING_ACTIVATION",
    "message": "User created. Activation email sent."
  }
  ```
- **Validations:** Email domain check, unique email.

### 1.2 Update User Roles
*Maps to: **UC-ADM-002 Update Role & Permission User***
- **Endpoint:** `PUT /users/{id}/roles`
- **Description:** Update user roles. Triggers force logout in Auth Service.
- **Request Body:**
  ```json
  {
    "roles": ["SUPERVISOR"],
    "reason": "Promotion"
  }
  ```
- **Response (200 OK):**
  ```json
  {
    "id": "u-123",
    "roles": ["SUPERVISOR"],
    "message": "Roles updated. User session invalidated."
  }
  ```

### 1.3 Soft Delete User
*Maps to: **UC-ADM-003 Nonaktifkan/Soft Delete User***
- **Endpoint:** `DELETE /users/{id}`
- **Description:** Deactivate a user (Soft Delete).
- **Query Params:** `?reason=RESIGN`
- **Response (200 OK):**
  ```json
  {
    "id": "u-123",
    "status": "INACTIVE",
    "message": "User deactivated successfully."
  }
  ```
- **Checks:** Must check for pending approvals/tasks before deactivation defined in business logic (or return warning).

### 1.4 Get User Details
- **Endpoint:** `GET /users/{id}`
- **Response (200 OK):**
  ```json
  {
    "id": "u-123",
    "fullName": "John Doe",
    "email": "john.doe@bank-xyz.com",
    "department": { "id": "dept-001", "name": "IT" },
    "status": "ACTIVE",
    "roles": ["OPERATOR"]
  }
  ```

---

## 2. Master Data: Departments & Cost Centers
*Maps to: **UC-ADM-016 Kelola Departemen/Cost Center***

### 2.1 Create Cost Center / Department
- **Endpoint:** `POST /departments`
- **Description:** Create a new Department or Cost Center.
- **Request Body:**
  ```json
  {
    "code": "IT-001",
    "name": "Information Technology",
    "budgetOwner": "Mr. CTO",
    "glSegment": "GL-999"
  }
  ```
- **Response (201 Created):**
  ```json
  {
    "id": "dept-001",
    "code": "IT-001",
    "status": "ACTIVE"
  }
  ```

### 2.2 List Departments
- **Endpoint:** `GET /departments`
- **Response (200 OK):** List of departments.

### 2.3 Update Department
- **Endpoint:** `PUT /departments/{id}`
- **Description:** Update details like Budget Owner.

---

## 3. Integration Events (Internal)
- **User Created:** Publish event `UserCreatedEvent` (for Audit, Notif).
- **User Deactivated:** Publish event `UserDeactivatedEvent`.
