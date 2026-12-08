package com.demo.parentportal.service;

import com.demo.parentportal.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class FacultySuiteService {

    private final JdbcTemplate jdbc;
    private final StaffService staffService;

    @Transactional(readOnly = true)
    public Map<String, Object> getFacultyProfile(String username) {
        User staff = staffService.getStaffUser(username);
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT fp.*, d.name AS department_name FROM faculty_profiles fp " +
                "JOIN departments d ON fp.department_id = d.id WHERE fp.user_id = ? AND fp.tenant_id = ?",
                staff.getId(), staff.getTenantId());
        if (rows.isEmpty()) {
            return Map.of("username", staff.getUsername(), "email", staff.getEmail(), "designation", "Faculty");
        }
        Map<String, Object> profile = new LinkedHashMap<>(rows.get(0));
        profile.put("username", staff.getUsername());
        profile.put("email", staff.getEmail());
        profile.put("phone", staff.getPhone());
        return profile;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getLessonPlan(String username, Long subjectId) {
        User staff = staffService.getStaffUser(username);
        staffService.verifyFacultySubjectAccess(staff, subjectId);
        return jdbc.queryForList(
                "SELECT * FROM lesson_plan_topics WHERE tenant_id = ? AND subject_id = ? ORDER BY unit_number, planned_date",
                staff.getTenantId(), subjectId);
    }

    @Transactional
    public Map<String, Object> markTopicCovered(String username, Long topicId, String remarks) {
        User staff = staffService.getStaffUser(username);
        List<Map<String, Object>> topics = jdbc.queryForList(
                "SELECT subject_id FROM lesson_plan_topics WHERE id = ? AND tenant_id = ?", topicId, staff.getTenantId());
        if (topics.isEmpty()) throw new RuntimeException("Topic not found");
        Long subjectId = ((Number) topics.get(0).get("subject_id")).longValue();
        staffService.verifyFacultySubjectAccess(staff, subjectId);

        jdbc.update("UPDATE lesson_plan_topics SET status = 'COMPLETED', actual_date = ? WHERE id = ?",
                LocalDate.now(), topicId);
        jdbc.update("INSERT INTO topic_coverage_log (tenant_id, topic_id, faculty_user_id, session_date, remarks) VALUES (?, ?, ?, ?, ?)",
                staff.getTenantId(), topicId, staff.getId(), LocalDate.now(), remarks);
        return Map.of("topicId", topicId, "status", "COMPLETED");
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getCourseFiles(String username, Long subjectId) {
        User staff = staffService.getStaffUser(username);
        staffService.verifyFacultySubjectAccess(staff, subjectId);
        return jdbc.queryForList(
                "SELECT * FROM course_files WHERE tenant_id = ? AND subject_id = ? ORDER BY created_at DESC",
                staff.getTenantId(), subjectId);
    }

    @Transactional
    public Map<String, Object> addCourseFile(String username, Long subjectId, String docType, String title, String fileUrl) {
        User staff = staffService.getStaffUser(username);
        staffService.verifyFacultySubjectAccess(staff, subjectId);
        jdbc.update("INSERT INTO course_files (tenant_id, subject_id, uploaded_by_user_id, doc_type, title, file_url, version_no, approval_status) VALUES (?, ?, ?, ?, ?, ?, 1, 'PENDING')",
                staff.getTenantId(), subjectId, staff.getId(), docType, title, fileUrl);
        return Map.of("uploaded", true, "title", title);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAttendanceCorrections(String username) {
        User staff = staffService.getStaffUser(username);
        boolean isAdmin = staff.getRole().getName().contains("ADMIN");
        if (isAdmin) {
            return jdbc.queryForList(
                    "SELECT acr.*, s.usn, s.first_name, s.last_name FROM attendance_correction_requests acr " +
                    "JOIN students s ON acr.student_id = s.id WHERE acr.tenant_id = ? ORDER BY acr.created_at DESC",
                    staff.getTenantId());
        }
        return jdbc.queryForList(
                "SELECT acr.*, s.usn, s.first_name, s.last_name FROM attendance_correction_requests acr " +
                "JOIN students s ON acr.student_id = s.id WHERE acr.tenant_id = ? AND acr.requested_by_user_id = ? ORDER BY acr.created_at DESC",
                staff.getTenantId(), staff.getId());
    }

    @Transactional
    public Map<String, Object> requestAttendanceCorrection(String username, Long studentId, Long subjectId, LocalDate date, String requestedStatus, String reason) {
        User staff = staffService.getStaffUser(username);
        staffService.verifyFacultySubjectAccess(staff, subjectId);
        jdbc.update("INSERT INTO attendance_correction_requests (tenant_id, student_id, subject_id, requested_by_user_id, attendance_date, requested_status, reason, status) VALUES (?, ?, ?, ?, ?, ?, ?, 'PENDING_HOD')",
                staff.getTenantId(), studentId, subjectId, staff.getId(), date, requestedStatus.toUpperCase(), reason);
        return Map.of("status", "PENDING_HOD");
    }

    @Transactional
    public Map<String, Object> reviewAttendanceCorrection(String username, Long id, String status) {
        User hod = staffService.getStaffUser(username);
        if (!hod.getRole().getName().contains("ADMIN")) {
            throw new AccessDeniedException("Only HOD/Admin can approve attendance corrections");
        }
        jdbc.update("UPDATE attendance_correction_requests SET status = ?, reviewed_by_user_id = ? WHERE id = ? AND tenant_id = ?",
                status.toUpperCase(), hod.getId(), id, hod.getTenantId());
        return Map.of("id", id, "status", status.toUpperCase());
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getCoAttainment(String username, Long subjectId) {
        User staff = staffService.getStaffUser(username);
        staffService.verifyFacultySubjectAccess(staff, subjectId);
        return jdbc.queryForList(
                "SELECT co.id, co.co_code, co.description, co.target_percent, " +
                "COALESCE(ROUND(SUM(qpm.marks_obtained) * 100.0 / NULLIF(SUM(qpm.max_marks), 0), 2), 0) AS attained_percent " +
                "FROM course_outcomes co " +
                "LEFT JOIN question_paper_marks qpm ON co.id = qpm.co_id " +
                "WHERE co.tenant_id = ? AND co.subject_id = ? " +
                "GROUP BY co.id, co.co_code, co.description, co.target_percent ORDER BY co.co_code",
                staff.getTenantId(), subjectId);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAssignments(String username, Long subjectId) {
        User staff = staffService.getStaffUser(username);
        staffService.verifyFacultySubjectAccess(staff, subjectId);
        return jdbc.queryForList(
                "SELECT * FROM assignments WHERE tenant_id = ? AND subject_id = ? ORDER BY due_date DESC",
                staff.getTenantId(), subjectId);
    }

    @Transactional
    public Map<String, Object> createAssignment(String username, Long subjectId, String title, String description, LocalDate dueDate, double maxMarks) {
        User staff = staffService.getStaffUser(username);
        staffService.verifyFacultySubjectAccess(staff, subjectId);
        jdbc.update("INSERT INTO assignments (tenant_id, subject_id, faculty_user_id, title, description, due_date, max_marks) VALUES (?, ?, ?, ?, ?, ?, ?)",
                staff.getTenantId(), subjectId, staff.getId(), title, description, dueDate, maxMarks);
        return Map.of("created", true, "title", title);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getExamDutiesAndValuation(String username) {
        User staff = staffService.getStaffUser(username);
        List<Map<String, Object>> duties = jdbc.queryForList(
                "SELECT * FROM exam_duties WHERE tenant_id = ? AND faculty_user_id = ? ORDER BY exam_date",
                staff.getTenantId(), staff.getId());
        List<Map<String, Object>> valuations = jdbc.queryForList(
                "SELECT va.*, s.code AS subject_code, s.title AS subject_title FROM valuation_assignments va " +
                "JOIN subjects s ON va.subject_id = s.id WHERE va.tenant_id = ? AND va.faculty_user_id = ?",
                staff.getTenantId(), staff.getId());
        return Map.of("duties", duties, "valuations", valuations);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getMentorMeetings(String username) {
        User staff = staffService.getStaffUser(username);
        return jdbc.queryForList(
                "SELECT mm.*, s.usn, s.first_name, s.last_name FROM mentor_meetings mm " +
                "JOIN students s ON mm.student_id = s.id WHERE mm.tenant_id = ? AND mm.proctor_user_id = ? ORDER BY mm.meeting_date DESC",
                staff.getTenantId(), staff.getId());
    }

    @Transactional
    public Map<String, Object> addMentorMeeting(String username, Long studentId, LocalDate meetingDate, String agenda, String minutes) {
        User staff = staffService.getStaffUser(username);
        staffService.verifyProctorStudentAccess(staff, studentId);
        jdbc.update("INSERT INTO mentor_meetings (tenant_id, proctor_user_id, student_id, meeting_date, agenda, minutes) VALUES (?, ?, ?, ?, ?, ?)",
                staff.getTenantId(), staff.getId(), studentId, meetingDate, agenda, minutes);
        return Map.of("logged", true);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getLeaveData(String username) {
        User staff = staffService.getStaffUser(username);
        List<Map<String, Object>> bal = jdbc.queryForList(
                "SELECT * FROM leave_balances WHERE tenant_id = ? AND user_id = ?", staff.getTenantId(), staff.getId());
        List<Map<String, Object>> reqs = jdbc.queryForList(
                "SELECT * FROM faculty_leave_requests WHERE tenant_id = ? AND faculty_user_id = ? ORDER BY created_at DESC",
                staff.getTenantId(), staff.getId());
        return Map.of("balance", bal.isEmpty() ? Map.of() : bal.get(0), "requests", reqs);
    }

    @Transactional
    public Map<String, Object> applyLeave(String username, String leaveType, LocalDate startDate, LocalDate endDate, String reason) {
        User staff = staffService.getStaffUser(username);
        jdbc.update("INSERT INTO faculty_leave_requests (tenant_id, faculty_user_id, leave_type, start_date, end_date, reason, status) VALUES (?, ?, ?, ?, ?, ?, 'PENDING_HOD')",
                staff.getTenantId(), staff.getId(), leaveType, startDate, endDate, reason);
        return Map.of("status", "PENDING_HOD");
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getTeachingFeedback(String username, Long subjectId) {
        User staff = staffService.getStaffUser(username);
        staffService.verifyFacultySubjectAccess(staff, subjectId);
        List<Map<String, Object>> forms = jdbc.queryForList(
                "SELECT * FROM teaching_feedback_forms WHERE tenant_id = ? AND subject_id = ? AND faculty_user_id = ?",
                staff.getTenantId(), subjectId, staff.getId());
        if (forms.isEmpty()) {
            return Map.of("visible", false, "reason", "No feedback form found");
        }
        Map<String, Object> form = forms.get(0);
        Long formId = ((Number) form.get("id")).longValue();
        int minResponses = ((Number) form.get("min_responses")).intValue();

        Map<String, Object> agg = jdbc.queryForMap(
                "SELECT COUNT(*) AS response_count, " +
                "ROUND(AVG(q1_clarity), 2) AS avg_clarity, " +
                "ROUND(AVG(q2_punctuality), 2) AS avg_punctuality, " +
                "ROUND(AVG(q3_engagement), 2) AS avg_engagement " +
                "FROM teaching_feedback_responses WHERE form_id = ?", formId);

        long count = ((Number) agg.get("response_count")).longValue();
        if (count < minResponses) {
            return Map.of("visible", false, "responseCount", count, "minRequired", minResponses,
                    "reason", "Hidden until minimum " + minResponses + " anonymized responses are collected");
        }
        return Map.of("visible", true, "summary", agg);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getMessageTemplates(String username) {
        User staff = staffService.getStaffUser(username);
        return jdbc.queryForList("SELECT * FROM message_templates WHERE tenant_id = ?", staff.getTenantId());
    }
}
