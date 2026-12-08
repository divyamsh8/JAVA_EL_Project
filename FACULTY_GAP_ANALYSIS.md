# Faculty Feature Set — Gap Analysis

| Area | Feature | Status | Existing Files / Notes |
|---|---|---|---|
| **A. Teaching Setup** | Faculty profile & workload summary | **Missing** | Needs `faculty_profiles`, `FacultyProfileController/Service` |
| | My Subjects / My Classes + CSV export | **Partial** | `StaffService.getStaffDashboard()`, `StaffOperationsService.getSubjectRoster()` |
| | Batch/lab-group splitting | **Missing** | Needs `class_batches` |
| | Syllabus & lesson plan + topic coverage log | **Missing** | Needs `lesson_plan_topics`, `topic_coverage_log` |
| | Course file (upload/versioning/HOD approval) | **Missing** | Needs `course_files` |
| **B. Timetable & Class Ops** | Personal weekly timetable | **Missing** | Needs faculty timetable endpoint |
| | Cancel / Reschedule | **Built** | `StaffOperationsService.cancelOrRescheduleClass()`, `StaffClassOpsPage.tsx` |
| | Class adjustments / substitute swap | **Missing** | Needs `class_adjustments` |
| **C. Attendance** | Fast marking, bulk, audit trail | **Built** | `StaffOperationsService.markBulkAttendance()`, `StaffAttendancePage.tsx` |
| | Retrospective correction request (HOD approval) | **Missing** | Needs `attendance_correction_requests` |
| | Attendance reports (defaulters, condonation) | **Partial** | `AnalyticsService` has averages; needs defaulters/condonation |
| | Absence alerts to teacher/proctor | **Built** | `AbsenceReportService`, `StaffAbsencesPage.tsx` |
| **D. Internal Assessment** | Assessment scheme setup | **Missing** | Needs `assessment_schemes`, `assessment_items` |
| | Marks entry grid + audit | **Built** | `StaffOperationsService.updateBulkMarks()`, `StaffMarksPage.tsx` |
| | CO–PO/PSO mapping & attainment (OBE) | **Missing** | Needs `course_outcomes`, `co_po_mapping`, `co_attainment`, `question_paper_marks` |
| | Assignment management & submissions | **Missing** | Needs `assignments`, `assignment_submissions` |
| **E. Exam Duties** | Exam duties, seating, valuation, SEE marks | **Missing** | Needs `exam_duties`, `valuation_assignments` |
| **F. Student Care** | Proctor dashboard, weak-student flags | **Built** | `StaffService.getMentees()`, `WeakStudentService`, `StaffWeakStudentsPage.tsx` |
| | Mentor meetings, concern notes, parent contact log, 360 view | **Missing** | Needs `mentor_meetings`, `concern_notes`, `parent_contact_log` |
| **G. Communication** | Announcements composer + SSE | **Built** | `StaffController.postAnnouncement()`, `StaffAnnouncementsPage.tsx` |
| | Message templates & bulk notify | **Missing** | Needs `message_templates` |
| **H. Faculty Admin** | Faculty leave & balance + HOD approval | **Missing** | Needs `faculty_leave_requests`, `leave_balances` |
| | Anonymized teaching feedback (min threshold) | **Missing** | Needs `teaching_feedback_forms`, `teaching_feedback_responses` |
| | Reports center (CSV/PDF) | **Partial** | `StaffAnalyticsPage.tsx` has CSV; needs unified Reports Center |
| **I. Analytics** | Attendance & marks graphs + CSV | **Built** | `AnalyticsService`, `StaffAnalyticsPage.tsx` |
