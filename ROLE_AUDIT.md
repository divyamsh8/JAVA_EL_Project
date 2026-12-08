# Role & Backend Gap Audit

## 1. Role Mapping & Login Matrix
| Role | Demo Username | Stored Role (`roles.name`) | SecurityConfig / `@PreAuthorize` | Expected Post-Login Route |
|---|---|---|---|---|
| Student | `stu_1DM24CS001` | `ROLE_STUDENT` | `hasAnyRole('STUDENT', 'SUPER_ADMIN')` | `/student` |
| Parent | `1DM24CS001` | `ROLE_PARENT` | `hasAnyRole('PARENT', 'SUPER_ADMIN')` | `/dashboard` |
| Faculty | `faculty_cse` | `ROLE_FACULTY` | `hasAnyRole('FACULTY', 'PROCTOR', 'SUPER_ADMIN', 'DEPT_ADMIN')` | `/staff` |
| Proctor | `proctor_cse` | `ROLE_PROCTOR` | `hasAnyRole('PROCTOR', 'SUPER_ADMIN', 'DEPT_ADMIN')` | `/staff` |
| HOD | `hod_cse` | `ROLE_DEPT_ADMIN` | `hasAnyRole('SUPER_ADMIN', 'DEPT_ADMIN')` | `/admin` |
| Admin | `admin` | `ROLE_SUPER_ADMIN` | `hasAnyRole('SUPER_ADMIN', 'DEPT_ADMIN')` | `/admin` |

## 2. Root Causes Found
1. **Post-Login Redirect**: `LoginPage.tsx` previously redirected `ROLE_FACULTY`, `ROLE_PROCTOR`, and `ROLE_STUDENT` to `/dashboard` (Parent Portal) instead of `/staff` and `/student`.
2. **Dataset Scale**: `DemoDataSeeder.java` previously seeded 41 students (`10..50`) and did not seed 1,000 students, 24 faculty, assignments, attendance, or marks in bulk.
3. **Cookies & CORS on `http://localhost`**: `SecurityConfig` allows `http://localhost:5173` with `allowCredentials(true)` and `JwtAuthenticationFilter` accepts both `HttpOnly` cookie and `Authorization: Bearer` header.
