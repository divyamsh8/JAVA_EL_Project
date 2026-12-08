package com.demo.parentportal.service;

import com.demo.parentportal.dto.AttendanceDTO;
import com.demo.parentportal.dto.CieMarksDTO;
import com.demo.parentportal.entity.Student;
import com.demo.parentportal.entity.User;
import com.demo.parentportal.repository.StudentRepository;
import com.demo.parentportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class StudentInsightsService {

    private final JdbcTemplate jdbc;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final ParentPortalService parentPortalService;
    private final BunkCalculatorService bunkCalculatorService;

    public Student resolveStudent(String username, Long requestedStudentId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<Student> students = studentRepository.findByStudentUserId(user.getId());
        if (students.isEmpty()) {
            students = studentRepository.findByUserId(user.getId());
        }
        if (students.isEmpty()) {
            throw new AccessDeniedException("No student profile linked");
        }
        Student student = students.get(0);
        if (requestedStudentId != null && !student.getId().equals(requestedStudentId)) {
            boolean isSibling = students.stream().anyMatch(s -> s.getId().equals(requestedStudentId));
            if (!isSibling) throw new AccessDeniedException("Cross-student access denied");
            student = students.stream().filter(s -> s.getId().equals(requestedStudentId)).findFirst().orElse(student);
        }
        if (!student.getTenantId().equals(user.getTenantId())) {
            throw new AccessDeniedException("Cross-tenant access denied");
        }
        return student;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getOverview(String username, Long studentId) {
        Student student = resolveStudent(username, studentId);
        AttendanceDTO att = parentPortalService.getAttendance(student.getId(), null);
        CieMarksDTO cie = parentPortalService.getCieMarks(student.getId(), null);
        Map<String, Object> bunk = bunkCalculatorService.calculate(student, 0);

        long below85 = att.getSubjects().stream().filter(s -> s.getPercentage().doubleValue() < 85.0).count();
        long below75 = att.getSubjects().stream().filter(s -> s.getPercentage().doubleValue() < 75.0).count();

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("overallAttendance", att.getOverallPercentage());
        out.put("below85Count", below85);
        out.put("below75Count", below75);
        out.put("attendanceSubjects", bunk.get("subjects"));
        out.put("cieSubjects", cie.getSubjects());
        out.put("healthStatus", below75 > 0 ? "AT_RISK" : (below85 > 0 ? "WATCH" : "HEALTHY"));
        return out;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getProctorship(String username, Long studentId) {
        Student student = resolveStudent(username, studentId);
        List<Map<String, Object>> proctors = jdbc.queryForList(
                "SELECT u.username, u.email, u.phone, fp.designation, fp.office_room " +
                "FROM proctor_assignments pa JOIN users u ON pa.proctor_user_id = u.id " +
                "LEFT JOIN faculty_profiles fp ON fp.user_id = u.id " +
                "WHERE pa.tenant_id = ? AND pa.student_id = ?",
                student.getTenantId(), student.getId());
        List<Map<String, Object>> meetings = jdbc.queryForList(
                "SELECT meeting_date, agenda, minutes FROM mentor_meetings WHERE tenant_id = ? AND student_id = ? ORDER BY meeting_date DESC",
                student.getTenantId(), student.getId());
        return Map.of(
                "proctor", proctors.isEmpty() ? Map.of() : proctors.get(0),
                "meetings", meetings
        );
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getLessonPlan(String username, Long subjectId) {
        Student student = resolveStudent(username, null);
        List<Map<String, Object>> topics = jdbc.queryForList(
                "SELECT unit_number, topic_title, planned_date, actual_date, status FROM lesson_plan_topics " +
                "WHERE tenant_id = ? AND subject_id = ? ORDER BY unit_number, planned_date",
                student.getTenantId(), subjectId);
        long completed = topics.stream().filter(t -> "COMPLETED".equals(t.get("status"))).count();
        double pct = topics.isEmpty() ? 0.0 : Math.round(completed * 1000.0 / topics.size()) / 10.0;
        return Map.of("topics", topics, "coveragePercent", pct);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getRegistration(String username, Long studentId) {
        Student student = resolveStudent(username, studentId);
        return jdbc.queryForList(
                "SELECT id, code, title, credits, 'CORE' AS nature, 'REGISTERED' AS status " +
                "FROM subjects WHERE tenant_id = ? AND department_id = ? ORDER BY code",
                student.getTenantId(), student.getDepartment().getId());
    }
}
