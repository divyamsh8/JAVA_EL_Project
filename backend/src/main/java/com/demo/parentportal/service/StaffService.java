package com.demo.parentportal.service;

import com.demo.parentportal.entity.*;
import com.demo.parentportal.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StaffService {

    private final UserRepository userRepository;
    private final FacultyAssignmentRepository facultyAssignmentRepository;
    private final ProctorAssignmentRepository proctorAssignmentRepository;
    private final StudentRepository studentRepository;

    public User getStaffUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Staff user not found: " + username));
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getStaffDashboard(String username) {
        User staff = getStaffUser(username);
        List<FacultyAssignment> assignments = facultyAssignmentRepository
                .findByTenantIdAndFacultyUserId(staff.getTenantId(), staff.getId());
        List<ProctorAssignment> mentees = proctorAssignmentRepository
                .findByTenantIdAndProctorUserId(staff.getTenantId(), staff.getId());

        List<Map<String, Object>> assignedSubjects = assignments.stream().map(a -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("assignmentId", a.getId());
            m.put("subjectId", a.getSubject().getId());
            m.put("subjectCode", a.getSubject().getCode());
            m.put("subjectName", a.getSubject().getTitle());
            m.put("termId", a.getTerm().getId());
            m.put("termName", a.getTerm().getName());
            m.put("section", a.getSection());
            return m;
        }).collect(Collectors.toList());

        Map<String, Object> dashboard = new LinkedHashMap<>();
        dashboard.put("username", staff.getUsername());
        dashboard.put("role", staff.getRole().getName());
        dashboard.put("assignedSubjectsCount", assignedSubjects.size());
        dashboard.put("assignedSubjects", assignedSubjects);
        dashboard.put("menteesCount", mentees.size());
        return dashboard;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getMentees(String username) {
        User staff = getStaffUser(username);
        List<ProctorAssignment> mentees = proctorAssignmentRepository
                .findByTenantIdAndProctorUserId(staff.getTenantId(), staff.getId());
        return mentees.stream().map(pa -> {
            Student s = pa.getStudent();
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("studentId", s.getId());
            m.put("usn", s.getUsn());
            m.put("name", s.getFirstName() + " " + s.getLastName());
            m.put("semester", s.getCurrentSem());
            m.put("courseCode", s.getCourse().getCode());
            return m;
        }).collect(Collectors.toList());
    }

    public void verifyFacultySubjectAccess(User staff, Long subjectId) {
        String role = staff.getRole().getName();
        if ("ROLE_SUPER_ADMIN".equals(role) || "ROLE_DEPT_ADMIN".equals(role)) {
            return;
        }
        boolean assigned = facultyAssignmentRepository.existsByTenantIdAndFacultyUserIdAndSubjectId(
                staff.getTenantId(), staff.getId(), subjectId);
        if (!assigned) {
            throw new AccessDeniedException("You are not assigned to subject " + subjectId);
        }
    }

    public void verifyProctorStudentAccess(User staff, Long studentId) {
        String role = staff.getRole().getName();
        if ("ROLE_SUPER_ADMIN".equals(role) || "ROLE_DEPT_ADMIN".equals(role)) {
            return;
        }
        boolean assigned = proctorAssignmentRepository.existsByTenantIdAndProctorUserIdAndStudentId(
                staff.getTenantId(), staff.getId(), studentId);
        if (!assigned) {
            throw new AccessDeniedException("Student " + studentId + " is not your mentee");
        }
    }
}
