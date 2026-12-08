package com.demo.parentportal.controller;

import com.demo.parentportal.dto.*;
import com.demo.parentportal.entity.Student;
import com.demo.parentportal.entity.User;
import com.demo.parentportal.repository.StudentRepository;
import com.demo.parentportal.repository.UserRepository;
import com.demo.parentportal.service.ParentPortalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/student")
@PreAuthorize("hasAnyRole('STUDENT', 'SUPER_ADMIN')")
@RequiredArgsConstructor
public class StudentPortalController {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final ParentPortalService parentPortalService;

    private Student getAuthenticatedStudent(Authentication auth, Long requestedStudentId) {
        User user = userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<Student> students = studentRepository.findByStudentUserId(user.getId());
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

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<StudentProfileDTO>> getProfile(
            Authentication auth, @RequestParam(required = false) Long studentId) {
        Student student = getAuthenticatedStudent(auth, studentId);
        return ResponseEntity.ok(ApiResponse.ok(
                parentPortalService.getStudentProfile(student.getId())));
    }

    @GetMapping("/attendance")
    public ResponseEntity<ApiResponse<List<AttendanceDTO>>> getAttendance(
            Authentication auth, @RequestParam(required = false) Long studentId, @RequestParam(required = false) Long termId) {
        Student student = getAuthenticatedStudent(auth, studentId);
        return ResponseEntity.ok(ApiResponse.ok(
                parentPortalService.getAttendance(student.getId(), termId)));
    }

    @GetMapping("/marks")
    public ResponseEntity<ApiResponse<List<CieMarksDTO>>> getMarks(
            Authentication auth, @RequestParam(required = false) Long studentId, @RequestParam(required = false) Long termId) {
        Student student = getAuthenticatedStudent(auth, studentId);
        return ResponseEntity.ok(ApiResponse.ok(
                parentPortalService.getCieMarks(student.getId(), termId)));
    }

    @GetMapping("/timetable")
    public ResponseEntity<ApiResponse<List<TimetableDTO>>> getTimetable(
            Authentication auth, @RequestParam(required = false) Long studentId) {
        Student student = getAuthenticatedStudent(auth, studentId);
        return ResponseEntity.ok(ApiResponse.ok(
                parentPortalService.getTimetable(student.getId())));
    }
}
