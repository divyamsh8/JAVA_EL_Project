package com.demo.parentportal.controller;

import com.demo.parentportal.dto.ApiResponse;
import com.demo.parentportal.service.AbsenceReportService;
import com.demo.parentportal.service.SseNotificationService;
import com.demo.parentportal.service.StaffOperationsService;
import com.demo.parentportal.service.StaffService;
import com.demo.parentportal.service.WeakStudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/staff")
@PreAuthorize("hasAnyRole('FACULTY', 'PROCTOR', 'SUPER_ADMIN', 'DEPT_ADMIN')")
@RequiredArgsConstructor
public class StaffController {

    private final StaffService staffService;
    private final StaffOperationsService staffOperationsService;
    private final AbsenceReportService absenceReportService;
    private final WeakStudentService weakStudentService;
    private final SseNotificationService sseNotificationService;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboard(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(staffService.getStaffDashboard(auth.getName())));
    }

    @GetMapping("/mentees")
    @PreAuthorize("hasAnyRole('PROCTOR', 'SUPER_ADMIN', 'DEPT_ADMIN')")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getMentees(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(staffService.getMentees(auth.getName())));
    }

    @GetMapping("/subjects/{subjectId}/roster")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getSubjectRoster(
            Authentication auth, @PathVariable Long subjectId) {
        return ResponseEntity.ok(ApiResponse.ok(staffOperationsService.getSubjectRoster(auth.getName(), subjectId)));
    }

    @PostMapping("/attendance/bulk")
    @SuppressWarnings("unchecked")
    public ResponseEntity<ApiResponse<Map<String, Object>>> markBulkAttendance(
            Authentication auth, @RequestBody Map<String, Object> body) {
        Long subjectId = Long.valueOf(body.get("subjectId").toString());
        LocalDate date = body.get("date") != null ? LocalDate.parse(body.get("date").toString()) : LocalDate.now();
        String reason = body.get("reason") != null ? body.get("reason").toString() : null;
        List<Map<String, Object>> entries = (List<Map<String, Object>>) body.get("entries");
        return ResponseEntity.ok(ApiResponse.ok(
                staffOperationsService.markBulkAttendance(auth.getName(), subjectId, date, reason, entries)));
    }

    @GetMapping("/subjects/{subjectId}/marks")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getSubjectMarks(
            Authentication auth, @PathVariable Long subjectId) {
        return ResponseEntity.ok(ApiResponse.ok(staffOperationsService.getSubjectMarks(auth.getName(), subjectId)));
    }

    @PostMapping("/marks/bulk")
    @SuppressWarnings("unchecked")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateBulkMarks(
            Authentication auth, @RequestBody Map<String, Object> body) {
        Long subjectId = Long.valueOf(body.get("subjectId").toString());
        List<Map<String, Object>> entries = (List<Map<String, Object>>) body.get("entries");
        return ResponseEntity.ok(ApiResponse.ok(
                staffOperationsService.updateBulkMarks(auth.getName(), subjectId, entries)));
    }

    @PostMapping("/class-updates")
    public ResponseEntity<ApiResponse<Object>> postClassUpdate(
            Authentication auth, @RequestBody Map<String, Object> body) {
        Long subjectId = Long.valueOf(body.get("subjectId").toString());
        String type = body.get("updateType") != null ? body.get("updateType").toString() : "NOTE";
        String title = body.get("title").toString();
        String content = body.get("content").toString();
        return ResponseEntity.ok(ApiResponse.ok(
                staffOperationsService.postClassUpdate(auth.getName(), subjectId, type, title, content)));
    }

    @PostMapping("/class-cancellations")
    public ResponseEntity<ApiResponse<Object>> cancelOrRescheduleClass(
            Authentication auth, @RequestBody Map<String, Object> body) {
        Long subjectId = Long.valueOf(body.get("subjectId").toString());
        LocalDate classDate = LocalDate.parse(body.get("classDate").toString());
        String periodSlot = body.get("periodSlot") != null ? body.get("periodSlot").toString() : null;
        String status = body.get("status") != null ? body.get("status").toString() : "CANCELLED";
        String reason = body.get("reason").toString();
        LocalDate reschedDate = body.get("rescheduledDate") != null ? LocalDate.parse(body.get("rescheduledDate").toString()) : null;
        String reschedSlot = body.get("rescheduledSlot") != null ? body.get("rescheduledSlot").toString() : null;
        return ResponseEntity.ok(ApiResponse.ok(
                staffOperationsService.cancelOrRescheduleClass(auth.getName(), subjectId, classDate, periodSlot, status, reason, reschedDate, reschedSlot)));
    }

    @GetMapping("/absences")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAbsenceReports(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(absenceReportService.getAbsenceReportsForStaff(auth.getName())));
    }

    @PatchMapping("/absences/{reportId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateAbsenceReport(
            Authentication auth, @PathVariable Long reportId, @RequestBody Map<String, Object> body) {
        String status = body.get("status") != null ? body.get("status").toString() : null;
        String remark = body.get("remark") != null ? body.get("remark").toString() : null;
        Boolean escalate = body.get("escalated") != null ? Boolean.valueOf(body.get("escalated").toString()) : null;
        return ResponseEntity.ok(ApiResponse.ok(
                absenceReportService.updateAbsenceStatus(auth.getName(), reportId, status, remark, escalate)));
    }

    @GetMapping("/weak-students")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getWeakStudents(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(weakStudentService.getWeakStudentsForStaff(auth.getName())));
    }

    @PostMapping("/weak-students/{flagId}/counsel")
    public ResponseEntity<ApiResponse<Map<String, Object>>> markCounseled(
            Authentication auth, @PathVariable Long flagId, @RequestBody Map<String, Object> body) {
        String note = body.get("note") != null ? body.get("note").toString() : "Counseled";
        return ResponseEntity.ok(ApiResponse.ok(weakStudentService.markCounseled(auth.getName(), flagId, note)));
    }

    @PostMapping("/announcements")
    public ResponseEntity<ApiResponse<Map<String, Object>>> postAnnouncement(
            Authentication auth, @RequestBody Map<String, Object> body) {
        var staff = staffService.getStaffUser(auth.getName());
        String title = body.get("title").toString();
        String content = body.get("content").toString();
        String priority = body.getOrDefault("priority", "NORMAL").toString();
        sseNotificationService.sendNotification(staff.getTenantId(), null,
                "[" + priority + "] " + title, content, "ANNOUNCEMENT");
        return ResponseEntity.ok(ApiResponse.ok(Map.of("published", true, "title", title, "priority", priority)));
    }
}
