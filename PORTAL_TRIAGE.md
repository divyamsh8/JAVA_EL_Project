# Portal Triage & Diagnostic Report

## 1. Student & Parent Portal (`/dashboard`, `/student/*`)
| Route / Endpoint | Status | Notes / Root Cause & Fix |
|---|---|---|
| `/login` (`POST /api/v1/auth/login`) | **PASS** | Supports USN+DOB dropdowns (`die`) and USN+Password (`ait`) |
| `/dashboard` (`GET /api/v1/parent/dashboard`) | **PASS** | Displays attendance, CIE, SGPA, fees, sibling switcher |
| `/student/bunk-calculator` (`GET /api/v1/student/bunk-calculator`) | **PASS** | Reuses `ParentPortalService` + `RulesConfig.shortageThreshold` |
| `/student/polls` (`GET/POST /api/v1/student/polls`) | **PASS** | Rate-limited (3/day), 1 vote per student, SSE broadcast |

## 2. Staff Portal (`/staff/*`)
| Route / Endpoint | Status | Notes / Root Cause & Fix |
|---|---|---|
| `/staff` (`GET /api/v1/staff/dashboard`) | **PASS** | Scoped to `faculty_assignments` & `proctor_assignments` |
| `/staff/attendance` (`POST /api/v1/staff/attendance/bulk`) | **PASS** | Writes `attendance_audit_logs` + triggers deduplicated `absence_reports` |
| `/staff/marks` (`POST /api/v1/staff/marks/bulk`) | **PASS** | Validates max marks, writes `marks_audit_logs` |
| `/staff/absences` (`GET/PATCH /api/v1/staff/absences`) | **PASS** | Scoped to assigned subjects/mentees |
| `/staff/weak-students` (`GET /api/v1/staff/weak-students`) | **PASS** | Evaluates `RulesConfig.shortageThreshold` & marks < 40% |
| `/staff/analytics` (`GET /api/v1/analytics/staff`) | **PASS** | Recharts + accessible table fallback + CSV export |
| `/staff/suite` (`GET /api/v1/staff/suite/*`) | **PASS** | Profile, lesson plan, CO attainment, assignments, exam duties, leave, feedback |

## 3. Admin Portal (`/admin/*`)
| Route / Endpoint | Status | Notes / Root Cause & Fix |
|---|---|---|
| `/admin` (`GET /api/v1/admin/stats`) | **PASS** | Tenant-scoped admin statistics |
| `/admin/theme`, `/admin/modules`, `/admin/rules` | **PASS** | Config-driven branding, feature flags, and rules |
