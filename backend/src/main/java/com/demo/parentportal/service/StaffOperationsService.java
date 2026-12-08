package com.demo.parentportal.service;

import com.demo.parentportal.entity.*;
import com.demo.parentportal.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StaffOperationsService {

    private final StaffService staffService;
    private final SubjectRepository subjectRepository;
    private final StudentRepository studentRepository;
    private final AttendanceRepository attendanceRepository;
    private final AttendanceAuditLogRepository attendanceAuditLogRepository;
    private final InternalMarkRepository internalMarkRepository;
    private final MarksAuditLogRepository marksAuditLogRepository;
    private final ClassUpdateRepository classUpdateRepository;
    private final ClassCancellationRepository classCancellationRepository;
    private final SseNotificationService sseNotificationService;
    private final AbsenceReportService absenceReportService;

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getSubjectRoster(String username, Long subjectId) {
        User staff = staffService.getStaffUser(username);
        staffService.verifyFacultySubjectAccess(staff, subjectId);

        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));
        List<Student> students = studentRepository.findByTenantIdAndDepartmentId(
                staff.getTenantId(), subject.getDepartment().getId());

        return students.stream().map(s -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("studentId", s.getId());
            m.put("usn", s.getUsn());
            m.put("name", s.getFirstName() + " " + s.getLastName());
            m.put("semester", s.getCurrentSem());
            return m;
        }).collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> markBulkAttendance(String username, Long subjectId, LocalDate date,
                                                   String reason, List<Map<String, Object>> entries) {
        User staff = staffService.getStaffUser(username);
        staffService.verifyFacultySubjectAccess(staff, subjectId);

        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        if (classCancellationRepository.existsByTenantIdAndSubjectIdAndClassDateAndStatus(
                staff.getTenantId(), subjectId, date, "CANCELLED")) {
            throw new IllegalStateException("Cannot mark attendance for a cancelled class on " + date);
        }

        int processed = 0;
        for (Map<String, Object> entry : entries) {
            Long studentId = Long.valueOf(entry.get("studentId").toString());
            String newStatus = entry.get("status").toString().toUpperCase();
            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new RuntimeException("Student not found: " + studentId));

            String monthName = date.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
            Attendance att = attendanceRepository.findByStudentIdAndSubjectId(studentId, subjectId)
                    .stream().findFirst().orElse(null);

            if (att == null) {
                att = Attendance.builder()
                        .tenantId(staff.getTenantId())
                        .student(student)
                        .subject(subject)
                        .term(subject.getTerm())
                        .month(monthName)
                        .totalClasses(0)
                        .attendedClasses(0)
                        .percentage(BigDecimal.ZERO)
                        .build();
            }

            String oldStatus = att.getRemarks();
            int total = (att.getTotalClasses() != null ? att.getTotalClasses() : 0) + 1;
            int attended = (att.getAttendedClasses() != null ? att.getAttendedClasses() : 0)
                    + (("PRESENT".equals(newStatus) || "LATE".equals(newStatus)) ? 1 : 0);
            att.setTotalClasses(total);
            att.setAttendedClasses(attended);
            att.setPercentage(total > 0
                    ? BigDecimal.valueOf(attended * 100.0 / total).setScale(2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO);
            att.setRemarks(newStatus + " (" + date + ")");
            Attendance saved = attendanceRepository.save(att);

            attendanceAuditLogRepository.save(AttendanceAuditLog.builder()
                    .tenantId(staff.getTenantId())
                    .attendanceId(saved.getId())
                    .studentId(studentId)
                    .subjectId(subjectId)
                    .changedByUserId(staff.getId())
                    .oldStatus(oldStatus)
                    .newStatus(newStatus)
                    .reason(reason != null ? reason : "Daily attendance")
                    .build());

            if ("ABSENT".equals(newStatus)) {
                absenceReportService.createAbsenceReportIfAbsent(staff.getTenantId(), student, subject, date);
            }

            processed++;
        }

        return Map.of("processed", processed, "subjectId", subjectId, "date", date.toString());
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getSubjectMarks(String username, Long subjectId) {
        User staff = staffService.getStaffUser(username);
        staffService.verifyFacultySubjectAccess(staff, subjectId);

        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));
        List<Student> students = studentRepository.findByTenantIdAndDepartmentId(
                staff.getTenantId(), subject.getDepartment().getId());

        return students.stream().map(s -> {
            List<InternalMark> marks = internalMarkRepository.findByStudentIdAndSubjectId(s.getId(), subjectId);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("studentId", s.getId());
            m.put("usn", s.getUsn());
            m.put("name", s.getFirstName() + " " + s.getLastName());
            m.put("marks", marks.stream().map(im -> Map.of(
                    "testName", im.getTestName(),
                    "marksObtained", im.getMarksObtained(),
                    "maxMarks", im.getMaxMarks()
            )).collect(Collectors.toList()));
            return m;
        }).collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> updateBulkMarks(String username, Long subjectId, List<Map<String, Object>> entries) {
        User staff = staffService.getStaffUser(username);
        staffService.verifyFacultySubjectAccess(staff, subjectId);

        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        int updated = 0;
        for (Map<String, Object> entry : entries) {
            Long studentId = Long.valueOf(entry.get("studentId").toString());
            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new RuntimeException("Student not found: " + studentId));

            String testName = entry.getOrDefault("testName", "CIE-1").toString();
            BigDecimal maxMarks = new BigDecimal(entry.getOrDefault("maxMarks", "50").toString());
            BigDecimal newMarks = new BigDecimal(entry.getOrDefault("marksObtained", "0").toString());

            if (newMarks.compareTo(maxMarks) > 0 || newMarks.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Marks must be between 0 and " + maxMarks);
            }

            InternalMark mark = internalMarkRepository.findByStudentIdAndSubjectId(studentId, subjectId)
                    .stream().filter(im -> testName.equalsIgnoreCase(im.getTestName())).findFirst()
                    .orElseGet(() -> InternalMark.builder()
                            .tenantId(staff.getTenantId())
                            .student(student)
                            .subject(subject)
                            .term(subject.getTerm())
                            .testName(testName)
                            .maxMarks(maxMarks)
                            .marksObtained(BigDecimal.ZERO)
                            .build());

            BigDecimal oldMarks = mark.getMarksObtained();
            mark.setMarksObtained(newMarks);
            mark.setMaxMarks(maxMarks);
            InternalMark saved = internalMarkRepository.save(mark);

            marksAuditLogRepository.save(MarksAuditLog.builder()
                    .tenantId(staff.getTenantId())
                    .internalMarkId(saved.getId())
                    .studentId(studentId)
                    .subjectId(subjectId)
                    .changedByUserId(staff.getId())
                    .componentName(testName)
                    .oldMarks(oldMarks)
                    .newMarks(newMarks)
                    .build());

            updated++;
        }
        return Map.of("updated", updated, "subjectId", subjectId);
    }

    @Transactional
    public ClassUpdate postClassUpdate(String username, Long subjectId, String updateType, String title, String content) {
        User staff = staffService.getStaffUser(username);
        staffService.verifyFacultySubjectAccess(staff, subjectId);

        ClassUpdate saved = classUpdateRepository.save(ClassUpdate.builder()
                .tenantId(staff.getTenantId())
                .subjectId(subjectId)
                .facultyUserId(staff.getId())
                .updateType(updateType != null ? updateType : "NOTE")
                .title(title)
                .content(content)
                .build());

        sseNotificationService.sendNotification(staff.getTenantId(), null,
                "Class Update: " + title, content, "CLASS_UPDATE");
        return saved;
    }

    @Transactional
    public ClassCancellation cancelOrRescheduleClass(String username, Long subjectId, LocalDate classDate,
                                                        String periodSlot, String status, String reason,
                                                        LocalDate rescheduledDate, String rescheduledSlot) {
        User staff = staffService.getStaffUser(username);
        staffService.verifyFacultySubjectAccess(staff, subjectId);

        ClassCancellation saved = classCancellationRepository.save(ClassCancellation.builder()
                .tenantId(staff.getTenantId())
                .subjectId(subjectId)
                .facultyUserId(staff.getId())
                .classDate(classDate)
                .periodSlot(periodSlot)
                .status(status != null ? status : "CANCELLED")
                .reason(reason)
                .rescheduledDate(rescheduledDate)
                .rescheduledSlot(rescheduledSlot)
                .build());

        sseNotificationService.sendNotification(staff.getTenantId(), null,
                "Class " + saved.getStatus() + " (" + classDate + ")",
                "Reason: " + reason + (rescheduledDate != null ? " | Rescheduled to " + rescheduledDate : ""),
                "CLASS_CANCELLATION");
        return saved;
    }
}
