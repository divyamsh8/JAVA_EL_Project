package com.demo.parentportal.service;

import com.demo.parentportal.entity.*;
import com.demo.parentportal.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WeakStudentService {

    private final WeakStudentFlagRepository weakStudentFlagRepository;
    private final AttendanceRepository attendanceRepository;
    private final InternalMarkRepository internalMarkRepository;
    private final FacultyAssignmentRepository facultyAssignmentRepository;
    private final ProctorAssignmentRepository proctorAssignmentRepository;
    private final RulesConfigRepository rulesConfigRepository;
    private final StaffService staffService;

    @Transactional
    public void evaluateWeakStudents(Long tenantId) {
        double threshold = rulesConfigRepository.findByTenantId(tenantId)
                .map(rc -> rc.getShortageThreshold() != null ? rc.getShortageThreshold().doubleValue() : 75.0)
                .orElse(75.0);

        List<Attendance> attendances = attendanceRepository.findAll().stream()
                .filter(a -> tenantId.equals(a.getTenantId())).toList();

        for (Attendance a : attendances) {
            if (a.getPercentage() != null && a.getPercentage().doubleValue() < threshold) {
                String reason = String.format("Attendance %.1f%% below %.0f%% threshold", a.getPercentage().doubleValue(), threshold);
                if (!weakStudentFlagRepository.existsByTenantIdAndStudentIdAndSubjectIdAndReason(
                        tenantId, a.getStudent().getId(), a.getSubject().getId(), reason)) {
                    weakStudentFlagRepository.save(WeakStudentFlag.builder()
                            .tenantId(tenantId)
                            .student(a.getStudent())
                            .subject(a.getSubject())
                            .reason(reason)
                            .severity(a.getPercentage().doubleValue() < 65.0 ? "HIGH" : "MEDIUM")
                            .build());
                }
            }
        }

        List<InternalMark> marks = internalMarkRepository.findAll().stream()
                .filter(m -> tenantId.equals(m.getTenantId())).toList();
        for (InternalMark m : marks) {
            if (m.getMaxMarks() != null && m.getMaxMarks().compareTo(BigDecimal.ZERO) > 0) {
                double pct = m.getMarksObtained().doubleValue() * 100.0 / m.getMaxMarks().doubleValue();
                if (pct < 40.0) {
                    String reason = String.format("%s score %.1f%% below 40%% pass mark", m.getTestName(), pct);
                    if (!weakStudentFlagRepository.existsByTenantIdAndStudentIdAndSubjectIdAndReason(
                            tenantId, m.getStudent().getId(), m.getSubject().getId(), reason)) {
                        weakStudentFlagRepository.save(WeakStudentFlag.builder()
                                .tenantId(tenantId)
                                .student(m.getStudent())
                                .subject(m.getSubject())
                                .reason(reason)
                                .severity("HIGH")
                                .build());
                    }
                }
            }
        }
    }

    @Transactional
    public List<Map<String, Object>> getWeakStudentsForStaff(String username) {
        User staff = staffService.getStaffUser(username);
        evaluateWeakStudents(staff.getTenantId());

        Set<Long> assignedSubjectIds = facultyAssignmentRepository
                .findByTenantIdAndFacultyUserId(staff.getTenantId(), staff.getId())
                .stream().map(fa -> fa.getSubject().getId()).collect(Collectors.toSet());
        Set<Long> menteeIds = proctorAssignmentRepository
                .findByTenantIdAndProctorUserId(staff.getTenantId(), staff.getId())
                .stream().map(pa -> pa.getStudent().getId()).collect(Collectors.toSet());
        boolean isAdmin = staff.getRole().getName().contains("ADMIN");

        return weakStudentFlagRepository.findByTenantIdOrderByFlaggedAtDesc(staff.getTenantId()).stream()
                .filter(f -> isAdmin
                        || (f.getSubject() != null && assignedSubjectIds.contains(f.getSubject().getId()))
                        || menteeIds.contains(f.getStudent().getId()))
                .map(f -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", f.getId());
                    m.put("studentId", f.getStudent().getId());
                    m.put("usn", f.getStudent().getUsn());
                    m.put("studentName", f.getStudent().getFirstName() + " " + f.getStudent().getLastName());
                    m.put("subjectCode", f.getSubject() != null ? f.getSubject().getCode() : "ALL");
                    m.put("reason", f.getReason());
                    m.put("severity", f.getSeverity());
                    m.put("counseled", f.getCounseled());
                    m.put("counselingNote", f.getCounselingNote());
                    return m;
                }).collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> markCounseled(String username, Long flagId, String note) {
        User staff = staffService.getStaffUser(username);
        WeakStudentFlag flag = weakStudentFlagRepository.findById(flagId)
                .orElseThrow(() -> new RuntimeException("Flag not found"));
        if (!flag.getTenantId().equals(staff.getTenantId())) {
            throw new AccessDeniedException("Cross-tenant access denied");
        }
        flag.setCounseled(true);
        flag.setCounselingNote(note);
        weakStudentFlagRepository.save(flag);
        return Map.of("id", flag.getId(), "counseled", true);
    }
}
