# Architecture Overview

## 1. Component Architecture
```mermaid
flowchart LR
  UI["React 18 + TypeScript SPA (:5173)"] -->|"Vite Proxy /api/*"| SEC["Spring Security 6 + JWT Filter (:8080)"]
  SEC --> CTRL["REST Controllers (/api/v1/*)"]
  CTRL --> SVC["Service Layer (Tenant & Ownership Checks)"]
  SVC --> REPO["Spring Data JPA & JdbcTemplate"]
  REPO --> DB["H2 / MySQL 8 (Flyway V1-V12)"]
  SVC --> SSE["SseNotificationService (Live Events)"]
```

## 2. Security & Ownership Model
- **Stateless JWT**: Stored in `HttpOnly` cookie or `Authorization: Bearer` header.
- **Role-Based Access Control**: `@PreAuthorize` on controllers + URL matchers in `SecurityConfig` (`ROLE_STUDENT`, `ROLE_PARENT`, `ROLE_FACULTY`, `ROLE_PROCTOR`, `ROLE_DEPT_ADMIN`, `ROLE_SUPER_ADMIN`).
- **Service-Layer Isolation**:
  - Students can only access their own `student_user_id` records.
  - Parents can only access their own linked `user_id` children/siblings.
  - Faculty can only access subjects in `faculty_assignments`; Proctors only mentees in `proctor_assignments`.
  - Cross-student, cross-faculty, and cross-role requests return `403 Forbidden`.
