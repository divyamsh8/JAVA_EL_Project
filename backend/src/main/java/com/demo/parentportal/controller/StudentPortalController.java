package com.demo.parentportal.controller;

import com.demo.parentportal.dto.*;
import com.demo.parentportal.entity.Student;
import com.demo.parentportal.entity.User;
import com.demo.parentportal.repository.StudentRepository;
import com.demo.parentportal.repository.UserRepository;
import com.demo.parentportal.service.BunkCalculatorService;
import com.demo.parentportal.service.ParentPortalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/student")
@PreAuthorize("hasAnyRole('STUDENT', 'PARENT', 'SUPER_ADMIN')")
@RequiredArgsConstructor
public class StudentPortalController {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final ParentPortalService parentPortalService;
    private final BunkCalculatorService bunkCalculatorService;

    private Student getAuthenticatedStudent(Authentication auth, Long requestedStudentId) {
        User user = userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<Student> students = studentRepository.findByStudentUserId(user.getId());
        if (students.isEmpty()) {
            students = studentRepository.findByUserId(user.getId());
        }
        if (students.isEmpty()) {
            throw new AccessDeniedException("No student profile linked to this account");
        }
        Student student = students.get(0);
        if (requestedStudentId != null && !student.getId().equals(requestedStudentId)) {
            throw new AccessDeniedException("Students cannot access another student's data");
        }
        if (!student.getTenantId().equals(user.getTenantId())) {
            throw new AccessDeniedException("Cross-tenant access denied");
        }
        return student;
    }

    @GetMapping("/attendance")
    public ResponseEntity<ApiResponse<AttendanceDTO>> getAttendance(
            Authentication auth, @RequestParam(required = false) Long studentId, @RequestParam(required = false) Long termId) {
        Student student = getAuthenticatedStudent(auth, studentId);
        return ResponseEntity.ok(ApiResponse.ok(
                parentPortalService.getAttendance(student.getId(), termId)));
    }

    @GetMapping("/marks")
    public ResponseEntity<ApiResponse<CieMarksDTO>> getMarks(
            Authentication auth, @RequestParam(required = false) Long studentId, @RequestParam(required = false) Long termId) {
        Student student = getAuthenticatedStudent(auth, studentId);
        return ResponseEntity.ok(ApiResponse.ok(
                parentPortalService.getCieMarks(student.getId(), termId)));
    }

    @GetMapping("/timetable")
    public ResponseEntity<ApiResponse<TimetableDTO>> getTimetable(
            Authentication auth, @RequestParam(required = false) Long studentId) {
        Student student = getAuthenticatedStudent(auth, studentId);
        return ResponseEntity.ok(ApiResponse.ok(
                parentPortalService.getTimetable(student.getId())));
    }

    @GetMapping("/bunk-calculator")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getBunkCalculator(
            Authentication auth, @RequestParam(defaultValue = "0") int whatIfSkip) {
        Student student = getAuthenticatedStudent(auth, null);
        return ResponseEntity.ok(ApiResponse.ok(bunkCalculatorService.calculate(student, whatIfSkip)));
    }

    @GetMapping("/polls")
    public ResponseEntity<ApiResponse<java.util.List<Map<String, Object>>>> getPolls(Authentication auth) {
        Student student = getAuthenticatedStudent(auth, null);
        return ResponseEntity.ok(ApiResponse.ok(bunkCalculatorService.getPolls(student)));
    }

    @PostMapping("/polls")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createPoll(
            Authentication auth, @RequestBody Map<String, Object> body) {
        Student student = getAuthenticatedStudent(auth, null);
        Long subjectId = Long.valueOf(body.get("subjectId").toString());
        String question = body.get("question").toString();
        LocalDate targetDate = body.get("targetDate") != null
                ? LocalDate.parse(body.get("targetDate").toString()) : LocalDate.now().plusDays(1);
        return ResponseEntity.ok(ApiResponse.ok(bunkCalculatorService.createPoll(student, subjectId, question, targetDate)));
    }

    @PostMapping("/polls/{pollId}/vote")
    public ResponseEntity<ApiResponse<Map<String, Object>>> votePoll(
            Authentication auth, @PathVariable Long pollId, @RequestBody Map<String, Object> body) {
        Student student = getAuthenticatedStudent(auth, null);
        return ResponseEntity.ok(ApiResponse.ok(bunkCalculatorService.votePoll(student, pollId, body.get("vote").toString())));
    }
}
