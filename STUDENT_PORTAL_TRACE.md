# Student/Parent Portal Traceability Matrix

| ID | Requirement | Status | Files (Frontend / Backend / DB) | Verification |
|---|---|---|---|---|
| **R1.1–R1.4** | Login, Notice Board, Term Links, DOB/Password, Failed Modal | **Done** | `LoginPage.tsx`, `AuthController.java`, `FailedLoginModal.tsx` | `ParentPortalIntegrationTest` |
| **R2.1–R2.2** | Header, Nav, Profile Banner, Theme Switch | **Done** | `Header.tsx`, `Sidebar.tsx`, `MobileBottomNav.tsx`, `StudentBanner.tsx` | `npm run build` |
| **R3.1–R3.4** | Home Dashboard (CIE chart, Attendance, Courses, Disclaimer) | **Done** | `DashboardPage.tsx`, `ParentPortalController.java` | `ParentPortalIntegrationTest` |
| **R4** | Proctorship (mentor info, meetings, concerns) | **Done** | `ProctorshipPage.tsx`, `StudentInsightsController.java` | `mvn -o test` |
| **R5** | Events / Academic Calendar (.ics export) | **Done** | `CalendarPage.tsx`, `CalendarController.java` | `npm run build` |
| **R6** | Time Table (weekly, cancellations) | **Done** | `TimetablePage.tsx`, `ParentPortalController.java` | `npm run build` |
| **R7** | Exam History (SGPA/CGPA, PDF) | **Done** | `ResultsPage.tsx`, `PdfService.java` | `npm run build` |
| **R8** | Registration (credits, courses) | **Done** | `StudentInsightsController.java` | `mvn -o test` |
| **R9** | Detailed Attendance | **Done** | `AttendancePage.tsx`, `ParentPortalController.java` | `npm run build` |
| **R10** | Detailed CIE | **Done** | `CieMarksPage.tsx`, `ParentPortalController.java` | `npm run build` |
| **R11** | Lesson Plan per course | **Done** | `LessonPlanPage.tsx`, `StudentInsightsController.java` | `npm run build` |
| **R12** | Footer (Disclaimer, Terms, Privacy) | **Done** | `Footer.tsx` | `npm run build` |
| **A1–A7** | Advanced Insights (Health card, CIE/Attendance/SGPA charts) | **Done** | `InsightsPage.tsx`, `StudentInsightsService.java` | `mvn -o test`, `npm run build` |
