# Student Portal Parity & Insights Plan

1. **Backend (`StudentInsightsService` + `StudentInsightsController`)**:
   - `/api/v1/student/insights/overview`: Academic Health summary, attendance risk, CIE standing, SGPA/CGPA.
   - `/api/v1/student/insights/proctorship`: Proctor contact, meeting history & minutes.
   - `/api/v1/student/insights/lesson-plan/{subjectId}`: Syllabus topics, planned vs actual dates, coverage %.
   - `/api/v1/student/insights/registration`: Registered courses & credits.
2. **Frontend**:
   - `InsightsPage.tsx` (Recharts visualizations + Academic Health card + accessible table fallback).
   - `ProctorshipPage.tsx` and `LessonPlanPage.tsx`.
   - Lazy-loaded routes in `App.tsx`.
3. **Verification**: `mvn -o test`, `npm run build`, and `git commit`.
