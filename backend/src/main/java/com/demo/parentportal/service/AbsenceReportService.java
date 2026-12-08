package com.demo.parentportal.service;

import com.demo.parentportal.entity.*;
import com.demo.parentportal.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AbsenceReportService {

    private final AbsenceReportRepository absenceReportRepository;
    private final FacultyAssignmentRepository facultyAssignmentRepository;
    private final ProctorAssignmentRepository proctorAssignmentRepository;
    private final SseNotificationService sseNotificationService;
    private final StaffService staffService;

    @Transactional
    public AbsenceReport createAbsenceReportIfAbsent(Long tenantId, Student student, Subject subject, LocalDate date) {
        if (absenceReportRepository.existsByTenantIdAndStudentIdAndSubjectIdAndAttendanceDate(
                tenantId, student.getId(), subject.getId(), date)) {
            return null; // Deduplicated
        }

        AbsenceReport report = absenceReportRepository.save(AbsenceReport.builder()
                .tenantId(tenantId)
                .student(student)
                .subject(subject)
                .attendanceDate(date)
                .status("OPEN")
                .escalated(false)
                .build());

        String title = "Absence Alert: " + student.getFirstName() + " " + student.getLastName();
        String msg = student.getUsn() + " marked ABSENT in " + subject.getCode() + " on " + date;

        // Notify subject teacher(s)
        facultyAssignmentRepository.findByTenantIdAndSubjectIdAndTermId(tenantId, subject.getId(), subject.getTerm().getId())
                .forEach(fa -> sseNotificationService.sendNotification(
                        tenantId, fa.getFacultyUser().getId(), title, msg, "ABSENCE_ALERT"));

        // Notify proctor(s)
        proctorAssignmentRepository.findByTenantIdAndStudentId(tenantId, student.getId())
                .forEach(pa -> sseNotificationService.sendNotification(
                        tenantId, pa.getProctorUser().getId(), title, msg, "ABSENCE_ALERT"));

        return report;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAbsenceReportsForStaff(String username) {
        User staff = staffService.getStaffUser(username);
        Set<Long> assignedSubjectIds = facultyAssignmentRepository
                .findByTenantIdAndFacultyUserId(staff.getTenantId(), staff.getId())
                .stream().map(fa -> fa.getSubject().getId()).collect(Collectors.toSet());
        Set<Long> menteeIds = proctorAssignmentRepository
                .findByTenantIdAndProctorUserId(staff.getTenantId(), staff.getId())
                .stream().map(pa -> pa.getStudent().getId()).collect(Collectors.toSet());

        boolean isAdmin = staff.getRole().getName().contains("ADMIN");

        return absenceReportRepository.findByTenantIdOrderByCreatedAtDesc(staff.getTenantId()).stream()
                .filter(ar -> isAdmin
                        || assignedSubjectIds.contains(ar.getSubject().getId())
                        || menteeIds.contains(ar.getStudent().getId()))
                .map(ar -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", ar.getId());
                    m.put("studentId", ar.getStudent().getId());
                    m.put("usn", ar.getStudent().getUsn());
                    m.put("studentName", ar.getStudent().getFirstName() + " " + ar.getStudent().getLastName());
                    m.put("subjectCode", ar.getSubject().getCode());
                    m.put("subjectTitle", ar.getSubject().getTitle());
                    m.put("attendanceDate", ar.getAttendanceDate().toString());
                    m.put("status", ar.getStatus());
                    m.put("remark", ar.getRemark());
                    m.put("escalated", ar.getEscalated());
                    return m;
                }).collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> updateAbsenceStatus(String username, Long reportId, String status, String remark, Boolean escalate) {
        User staff = staffService.getStaffUser(username);
        AbsenceReport ar = absenceReportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Absence report not found"));
        if (!ar.getTenantId().equals(staff.getTenantId())) {
            throw new AccessDeniedException("Cross-tenant access denied");
        }
        if (status != null) ar.setStatus(status.toUpperCase());
        if (remark != null) ar.setRemark(remark);
        if (escalate != null) ar.setEscalated(escalate);
        ar.setAcknowledgedByUserId(staff.getId());
        absenceReportRepository.save(ar);
        return Map.of("id", ar.getId(), "status", ar.getStatus(), "escalated", ar.getEscalated());
    }
}
