package com.demo.parentportal.controller;

import com.demo.parentportal.dto.ApiResponse;
import com.demo.parentportal.service.FacultySuiteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/staff/suite")
@PreAuthorize("hasAnyRole('FACULTY', 'PROCTOR', 'SUPER_ADMIN', 'DEPT_ADMIN')")
@RequiredArgsConstructor
public class FacultySuiteController {

    private final FacultySuiteService facultySuiteService;

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getProfile(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(facultySuiteService.getFacultyProfile(auth.getName())));
    }

    @GetMapping("/subjects/{subjectId}/lesson-plan")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getLessonPlan(
            Authentication auth, @PathVariable Long subjectId) {
        return ResponseEntity.ok(ApiResponse.ok(facultySuiteService.getLessonPlan(auth.getName(), subjectId)));
    }

    @PostMapping("/lesson-plan/{topicId}/cover")
    public ResponseEntity<ApiResponse<Map<String, Object>>> markTopicCovered(
            Authentication auth, @PathVariable Long topicId, @RequestBody(required = false) Map<String, Object> body) {
        String remarks = body != null && body.get("remarks") != null ? body.get("remarks").toString() : "";
        return ResponseEntity.ok(ApiResponse.ok(facultySuiteService.markTopicCovered(auth.getName(), topicId, remarks)));
    }

    @GetMapping("/subjects/{subjectId}/course-files")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getCourseFiles(
            Authentication auth, @PathVariable Long subjectId) {
        return ResponseEntity.ok(ApiResponse.ok(facultySuiteService.getCourseFiles(auth.getName(), subjectId)));
    }

    @PostMapping("/subjects/{subjectId}/course-files")
    public ResponseEntity<ApiResponse<Map<String, Object>>> addCourseFile(
            Authentication auth, @PathVariable Long subjectId, @RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(ApiResponse.ok(facultySuiteService.addCourseFile(
                auth.getName(), subjectId,
                body.getOrDefault("docType", "NOTE").toString(),
                body.get("title").toString(),
                body.getOrDefault("fileUrl", "/docs/sample.pdf").toString())));
    }

    @GetMapping("/attendance-corrections")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getCorrections(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(facultySuiteService.getAttendanceCorrections(auth.getName())));
    }

    @PostMapping("/attendance-corrections")
    public ResponseEntity<ApiResponse<Map<String, Object>>> requestCorrection(
            Authentication auth, @RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(ApiResponse.ok(facultySuiteService.requestAttendanceCorrection(
                auth.getName(),
                Long.valueOf(body.get("studentId").toString()),
                Long.valueOf(body.get("subjectId").toString()),
                LocalDate.parse(body.get("attendanceDate").toString()),
                body.get("requestedStatus").toString(),
                body.get("reason").toString())));
    }

    @PatchMapping("/attendance-corrections/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'DEPT_ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> reviewCorrection(
            Authentication auth, @PathVariable Long id, @RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(ApiResponse.ok(
                facultySuiteService.reviewAttendanceCorrection(auth.getName(), id, body.get("status").toString())));
    }

    @GetMapping("/subjects/{subjectId}/co-attainment")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getCoAttainment(
            Authentication auth, @PathVariable Long subjectId) {
        return ResponseEntity.ok(ApiResponse.ok(facultySuiteService.getCoAttainment(auth.getName(), subjectId)));
    }

    @GetMapping("/subjects/{subjectId}/assignments")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAssignments(
            Authentication auth, @PathVariable Long subjectId) {
        return ResponseEntity.ok(ApiResponse.ok(facultySuiteService.getAssignments(auth.getName(), subjectId)));
    }

    @PostMapping("/subjects/{subjectId}/assignments")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createAssignment(
            Authentication auth, @PathVariable Long subjectId, @RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(ApiResponse.ok(facultySuiteService.createAssignment(
                auth.getName(), subjectId,
                body.get("title").toString(),
                body.getOrDefault("description", "").toString(),
                LocalDate.parse(body.get("dueDate").toString()),
                Double.parseDouble(body.getOrDefault("maxMarks", "10").toString()))));
    }

    @GetMapping("/exam-duties")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getExamDuties(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(facultySuiteService.getExamDutiesAndValuation(auth.getName())));
    }

    @GetMapping("/mentor-meetings")
    @PreAuthorize("hasAnyRole('PROCTOR', 'SUPER_ADMIN', 'DEPT_ADMIN')")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getMentorMeetings(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(facultySuiteService.getMentorMeetings(auth.getName())));
    }

    @PostMapping("/mentor-meetings")
    @PreAuthorize("hasAnyRole('PROCTOR', 'SUPER_ADMIN', 'DEPT_ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> addMentorMeeting(
            Authentication auth, @RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(ApiResponse.ok(facultySuiteService.addMentorMeeting(
                auth.getName(),
                Long.valueOf(body.get("studentId").toString()),
                LocalDate.parse(body.get("meetingDate").toString()),
                body.get("agenda").toString(),
                body.getOrDefault("minutes", "").toString())));
    }

    @GetMapping("/leave")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getLeaveData(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(facultySuiteService.getLeaveData(auth.getName())));
    }

    @PostMapping("/leave")
    public ResponseEntity<ApiResponse<Map<String, Object>>> applyLeave(
            Authentication auth, @RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(ApiResponse.ok(facultySuiteService.applyLeave(
                auth.getName(),
                body.get("leaveType").toString(),
                LocalDate.parse(body.get("startDate").toString()),
                LocalDate.parse(body.get("endDate").toString()),
                body.get("reason").toString())));
    }

    @GetMapping("/subjects/{subjectId}/feedback")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTeachingFeedback(
            Authentication auth, @PathVariable Long subjectId) {
        return ResponseEntity.ok(ApiResponse.ok(facultySuiteService.getTeachingFeedback(auth.getName(), subjectId)));
    }

    @GetMapping("/message-templates")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getMessageTemplates(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(facultySuiteService.getMessageTemplates(auth.getName())));
    }
}
