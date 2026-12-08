package com.demo.parentportal.service;

import com.demo.parentportal.entity.*;
import com.demo.parentportal.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final StaffService staffService;
    private final AttendanceRepository attendanceRepository;
    private final InternalMarkRepository internalMarkRepository;
    private final FacultyAssignmentRepository facultyAssignmentRepository;
    private final WeakStudentFlagRepository weakStudentFlagRepository;
    private final AbsenceReportRepository absenceReportRepository;
    private final ClassCancellationRepository classCancellationRepository;

    @Transactional(readOnly = true)
    public Map<String, Object> getStaffAnalytics(String username) {
        User staff = staffService.getStaffUser(username);
        Long tenantId = staff.getTenantId();
        boolean isAdmin = staff.getRole().getName().contains("ADMIN");

        Set<Long> assignedSubjectIds = facultyAssignmentRepository
                .findByTenantIdAndFacultyUserId(tenantId, staff.getId())
                .stream().map(fa -> fa.getSubject().getId()).collect(Collectors.toSet());

        List<Attendance> attendances = attendanceRepository.findAll().stream()
                .filter(a -> tenantId.equals(a.getTenantId())
                        && (isAdmin || assignedSubjectIds.contains(a.getSubject().getId())))
                .toList();

        Map<String, List<Double>> bySubject = new LinkedHashMap<>();
        int belowThreshold = 0;
        for (Attendance a : attendances) {
            String key = a.getSubject().getCode() + " - " + a.getSubject().getTitle();
            double pct = a.getPercentage() != null ? a.getPercentage().doubleValue() : 0.0;
            bySubject.computeIfAbsent(key, k -> new ArrayList<>()).add(pct);
            if (pct < 75.0) belowThreshold++;
        }

        List<Map<String, Object>> subjectAttendance = bySubject.entrySet().stream().map(e -> {
            double avg = e.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("subject", e.getKey());
            m.put("avgAttendance", Math.round(avg * 10.0) / 10.0);
            m.put("records", e.getValue().size());
            return m;
        }).collect(Collectors.toList());

        List<InternalMark> marks = internalMarkRepository.findAll().stream()
                .filter(m -> tenantId.equals(m.getTenantId())
                        && (isAdmin || assignedSubjectIds.contains(m.getSubject().getId())))
                .toList();

        int[] bands = new int[4]; // 0-39, 40-59, 60-79, 80-100
        for (InternalMark m : marks) {
            if (m.getMaxMarks() != null && m.getMaxMarks().doubleValue() > 0) {
                double pct = m.getMarksObtained().doubleValue() * 100.0 / m.getMaxMarks().doubleValue();
                if (pct < 40) bands[0]++;
                else if (pct < 60) bands[1]++;
                else if (pct < 80) bands[2]++;
                else bands[3]++;
            }
        }

        List<Map<String, Object>> marksDistribution = List.of(
                Map.of("band", "0-39%", "count", bands[0]),
                Map.of("band", "40-59%", "count", bands[1]),
                Map.of("band", "60-79%", "count", bands[2]),
                Map.of("band", "80-100%", "count", bands[3])
        );

        return Map.of(
                "subjectAttendance", subjectAttendance,
                "belowThresholdCount", belowThreshold,
                "marksDistribution", marksDistribution
        );
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getAdminAnalytics(String username) {
        User admin = staffService.getStaffUser(username);
        Long tenantId = admin.getTenantId();

        long weakCount = weakStudentFlagRepository.findByTenantIdOrderByFlaggedAtDesc(tenantId).size();
        long absenceCount = absenceReportRepository.findByTenantIdOrderByCreatedAtDesc(tenantId).size();
        long cancellationCount = classCancellationRepository.findAll().stream()
                .filter(c -> tenantId.equals(c.getTenantId())).count();

        return Map.of(
                "atRiskCount", weakCount,
                "absenceAlertCount", absenceCount,
                "classCancellationCount", cancellationCount
        );
    }
}
