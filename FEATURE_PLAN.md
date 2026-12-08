# Feature Plan

## Phase 1: Roles, Assignments & Portal Shells
- **DB (`V3__roles_and_assignments.sql`)**:
  - Add roles: `STUDENT`, `FACULTY`, `PROCTOR`.
  - Add `user_id` (nullable FK) to `students` so students can log in.
  - Add `faculty_assignments` (`id`, `tenant_id`, `faculty_user_id`, `subject_id`, `term_id`, `section`, `academic_year`).
  - Add `proctor_assignments` (`id`, `tenant_id`, `proctor_user_id`, `student_id`).
  - Add new module registry entries (`bunk_calculator`, `absence_alerts`, `staff_portal`, `analytics`) and seed demo `STUDENT`, `FACULTY`, `PROCTOR` users.
- **Backend**:
  - Update `SecurityConfig` matchers for `/api/v1/student/**` (`STUDENT`), `/api/v1/staff/**` (`FACULTY`, `PROCTOR`), and `/api/v1/admin/**`.
  - Add `StaffController`, `StaffService`, `StudentPortalController`, `FacultyAssignmentRepository`, `ProctorAssignmentRepository`.
- **Frontend**:
  - Add `/student/*` routes (reusing student views + bunk calculator), `/staff/*` routes (`StaffLayout`, `StaffSidebar`, `StaffDashboardPage`), and `/admin/*` routes.

## Phase 2: Staff Attendance, Marks & Class Operations
- **DB (`V4__staff_operations_and_audit.sql`)**:
  - Add `attendance_audit_logs`, `marks_audit_logs`, `class_updates`, `class_cancellations`, `edit_window_hours` in `tenant_settings`.
- **Backend**:
  - Bulk attendance marking, edit with reason & audit trail, edit window check.
  - Marks grid entry, CSV import/export, publish/unpublish, audit trail.
  - Class updates, cancel/reschedule class (updates timetable, excludes cancelled from held count, notifies via SSE).
- **Frontend**:
  - `StaffAttendancePage.tsx` (mobile-friendly one-tap, bulk mark, undo, offline queue).
  - `StaffMarksPage.tsx` (spreadsheet grid, CSV import/export, publish toggle).
  - `StaffClassOpsPage.tsx` (post update, cancel/reschedule).

## Phase 3: Absence Reporting & Notifications
- **DB (`V5__absence_reports.sql`)**:
  - `absence_reports` (`id`, `tenant_id`, `student_id`, `subject_id`, `attendance_date`, `status`, `remark`, `acknowledged_by`, `escalated`, `created_at`) with unique constraint `(tenant_id, student_id, subject_id, attendance_date)` for deduplication.
- **Backend**:
  - Auto-create `absence_report` on `ABSENT` mark, notify subject teacher + proctor (+ parent if enabled) via `SseNotificationService`.
  - Consecutive-absence / low-attendance escalation to proctor & HOD.
  - Staff acknowledge/remark/informed-leave/escalate endpoints.
- **Frontend**:
  - `StaffAbsencesPage.tsx` + absence status badges in Student/Parent AttendancePage.

## Phase 4: Weak-Student Detection & Views
- **DB (`V6__weak_student_flags.sql`)**:
  - `weak_student_flags` (`id`, `tenant_id`, `student_id`, `subject_id`, `reason`, `severity`, `counseled`, `counseling_note`, `flagged_at`).
- **Backend**:
  - Configurable rule evaluation (attendance < threshold, marks < pass %, declining trend, repeated absences).
  - Faculty scoped to assigned students; Proctor scoped to mentees across subjects.
- **Frontend**:
  - `StaffWeakStudentsPage.tsx` with sparklines, counseling notes, and status toggle.

## Phase 5: Analytics Dashboards & Graphs
- **Backend**:
  - `AnalyticsController` & `AnalyticsService` with SQL aggregate queries for Staff (class/subject/section trends, marks histogram), Admin (department-level, at-risk counts, cancellations), and Student.
- **Frontend**:
  - `StaffAnalyticsPage.tsx` and `AdminAnalyticsPage.tsx` using Recharts with loading/empty/error states, accessible table fallback, and CSV export.

## Phase 6: Bunk Calculator & Class Polls
- **DB (`V7__bunk_calculator_and_polls.sql`)**:
  - `bunk_polls` (`id`, `tenant_id`, `creator_student_id`, `subject_id`, `section`, `question`, `target_date`, `deadline`, `status`, `created_at`).
  - `bunk_votes` (`id`, `poll_id`, `student_id`, `vote`, `created_at`) with unique `(poll_id, student_id)`.
- **Backend**:
  - `BunkCalculatorService` reusing `ParentPortalService` attendance rules: safe-to-skip, must-attend, what-if, timetable-aware tomorrow impact, safe score & streak.
  - Poll creation (rate-limited 3/day, profanity/length check, cancelled-class check, impact check) + voting (1 vote/student, creator can't vote twice) + SSE broadcast.
- **Frontend**:
  - `BunkCalculatorPage.tsx` with interactive what-if slider, tomorrow's impact, and live class polls.

## Phase 7: Announcements Overhaul
- **DB (`V8__announcements_overhaul.sql`)**:
  - Add `target_section`, `target_subject_id`, `priority`, `scheduled_at`, `pinned`, `attachment_url` to `announcements` + `announcement_reads` table.
- **Backend & Frontend**:
  - Staff/Admin composer, urgent banner, unread badge, date grouping, read receipts.

## Phase 8 & 9: Performance, Animations/3D, Mobile/PWA, Security & Docs
- Caffeine caching, HikariCP tuning, SQL indexes, `@Async` notifications, React `lazy()` code splitting, Framer Motion + optional lazy Three.js hero with `prefers-reduced-motion` and "Reduce effects" toggle, Playwright mobile/desktop verification, `README.md` & `CHANGELOG.md`.
