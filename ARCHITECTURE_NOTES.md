# Architecture Notes

## 1. Backend Architecture (Frozen)
- **Stack**: Java 21, Spring Boot 3.3.5, Spring Security 6, Spring Data JPA, Flyway, H2 (MySQL mode) / MySQL 8, OpenPDF, JJWT.
- **Package Layout**: `com.demo.parentportal.{config, controller, dto, entity, repository, security, service}`
  - New feature packages will follow this exact pattern or live under `com.demo.parentportal.features.<feature>.{controller, dto, entity, repository, service}` if isolated, or directly in the existing layers.
- **Layering**: `Controller` → `Service` → `Repository` → `Entity`.
  - Controllers return `ResponseEntity<ApiResponse<T>>` or `ResponseEntity<T>`.
  - `GlobalExceptionHandler` (`@RestControllerAdvice`) handles exceptions uniformly.
- **Security & Auth**:
  - JWT stored in `HttpOnly` cookie (`jwt`) or `Authorization: Bearer` header, parsed by `JwtAuthenticationFilter`.
  - `SecurityConfig` defines URL matchers (`/api/v1/auth/**`, `/api/v1/public/**`, `/api/v1/tenant/**` permitAll; `/api/v1/admin/**` for `SUPER_ADMIN`, `DEPT_ADMIN`; `/api/v1/parent/**` for `PARENT`, `SUPER_ADMIN`).
  - `@EnableMethodSecurity` is enabled, allowing `@PreAuthorize` on controller/service methods.
- **Tenant Scoping & Ownership**:
  - `User` has `tenantId` and `role`.
  - `ParentPortalService` resolves the authenticated user's `Parent` and `Student` records, verifying `student.getParent().getUser().getId().equals(currentUser.getId())` and `tenantId` matching.
- **Notifications & SSE**:
  - `SseNotificationService` manages `CopyOnWriteArrayList<SseEmitter>` with 30-min timeout.
  - `sendNotification(tenantId, userId, title, message, type)` persists a `Notification` entity and broadcasts `NOTIFICATION` SSE events.
- **Module Registry & Feature Flags**:
  - `modules` table + `tenant_modules` (`tenant_id`, `module_id`, `is_enabled`).
  - `TenantService.getTenantConfig()` returns enabled modules and `tenant_settings` (`attendanceThreshold`, `lowAttendanceAlertThreshold`, etc.).
- **Migrations**:
  - Flyway in `backend/src/main/resources/db/migration/` (`V1__schema.sql`, `V2__seed.sql`).
  - All new schema changes must be additive in `V3__...sql`, `V4__...sql`, etc.

## 2. Frontend Architecture
- **Stack**: React 18, TypeScript (strict), Vite, React Router v6, Bootstrap 5 / react-bootstrap, Recharts, Lucide React, Axios, i18next, `vite-plugin-pwa`.
- **Structure**:
  - `src/api/client.ts`: Axios instance with `withCredentials: true` and typed API wrappers.
  - `src/context/AuthContext.tsx`: Auth state, user role, login/logout.
  - `src/theme/ThemeContext.tsx`: Tenant config, theme CSS variables, module flags.
  - `src/App.tsx`: `BrowserRouter` with `Routes` and role-based guards.
  - `src/components/`: Shared `Header`, `Sidebar`, `AdminSidebar`, `MobileBottomNav`, `Footer`, `StudentBanner`.
