# Changelog

## [2.0.0] - 2026-12-08
### Added
- **Roles & Portals (Phase 1)**: `ROLE_PROCTOR` and `ROLE_STUDENT`, `faculty_assignments`, `proctor_assignments`, `/staff/*` portal shell, `/student/*` portal routes, and strict RBAC + ownership checks.
- **Staff Operations (Phase 2)**: Bulk attendance marking, internal marks entry with validation, `attendance_audit_logs`, `marks_audit_logs`, `class_updates`, and `class_cancellations` with live SSE notifications.
- **Absence Reporting (Phase 3)**: Deduplicated `absence_reports` auto-created on `ABSENT` marks, SSE alerts to subject teacher & proctor, and staff acknowledge/informed-leave/escalate workflow.
- **Weak-Student Detection (Phase 4)**: Configurable rule evaluation (`weak_student_flags`), faculty/proctor scoped views, and counseling notes.
- **Analytics (Phase 5)**: Staff & Admin analytics endpoints (`/api/v1/analytics/staff`, `/api/v1/analytics/admin`), Recharts visualizations, accessible table fallback, and CSV export.
- **Bunk Calculator & Class Polls (Phase 6)**: Per-subject safe-to-skip, must-attend, what-if simulator, and rate-limited class polls (`bunk_polls`, `bunk_votes`).
- **Announcements Overhaul (Phase 7)**: Priority levels, pinning, section targeting, read receipts (`V8__announcements_overhaul.sql`), and staff composer.
- **Performance & Tests (Phase 8-9)**: Route-level `React.lazy` code-splitting for all new portal pages and `NewFeaturesIntegrationTest` covering RBAC and bunk calculator.
